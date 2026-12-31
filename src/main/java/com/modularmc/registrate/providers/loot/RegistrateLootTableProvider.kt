package com.modularmc.registrate.providers.loot

import com.modularmc.registrate.AbstractRegistrate
import com.modularmc.registrate.internal.util.RegistrateLogger
import com.modularmc.registrate.providers.core.ProviderType
import com.modularmc.registrate.util.nullness.NonNullConsumer

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.data.loot.LootTableProvider.SubProviderEntry
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.util.ProblemReporter
import net.minecraft.util.context.ContextKeySet
import net.minecraft.world.level.storage.loot.ValidationContextSource
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.neoforged.neoforge.data.event.DatapackRegistryGatherer

import com.google.common.collect.HashMultimap
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import org.apache.commons.lang3.function.TriFunction

import java.util.function.Consumer

/** 收集模组的掉落表回调，交给原版引导器处理随机序列、加载条件和注册表校验。 */
open class RegistrateLootTableProvider(private val parent: AbstractRegistrate<*>) {
	/** 按参数集和工厂组织一类掉落表。工厂在每次引导时创建子提供器，不能跨轮次复用输出。 */
	interface LootType<T : LootTableSubProvider> {
		/** 使用本次输出及所属模组创建生成器，在生成阶段调用 [callback] 收集该类掉落表。 */
		fun getLootCreator(output: LootTableSubProvider.Context, parent: AbstractRegistrate<*>, callback: Consumer<T>): T

		/** 返回此类掉落表允许使用的上下文参数集合。 */
		fun getLootSet(): ContextKeySet

		companion object {
			@JvmField
			val BLOCK = register("block", LootContextParamSets.BLOCK, ::RegistrateBlockLootTables)

			@JvmField
			val ENTITY = register("entity", LootContextParamSets.ENTITY, ::RegistrateEntityLootTables)

			/** 登记一类掉落表的参数集合与生成器工厂。同名登记会替换该类的定义。 */
			@JvmStatic
			fun <T : LootTableSubProvider> register(name: String, set: ContextKeySet, factory: TriFunction<LootTableSubProvider.Context, AbstractRegistrate<*>, Consumer<T>, T>): LootType<T> {
				val type = object : LootType<T> {
					override fun getLootCreator(output: LootTableSubProvider.Context, parent: AbstractRegistrate<*>, callback: Consumer<T>): T = factory.apply(output, parent, callback)

					override fun getLootSet(): ContextKeySet = set
				}
				lootTypes[name] = type
				return type
			}
		}
	}

	private val specialLootActions = HashMultimap.create<LootType<*>, Consumer<LootTableSubProvider>>()
	private val lootActions = HashMultimap.create<ContextKeySet, Consumer<LootTableSubProvider.Context>>()
	private val validators = Object2ObjectOpenHashMap<LootType<*>, RegistrateLootTables>()

	/** 为指定类型追加回调。类型键保证回调只接收由同一工厂创建的生成器。 */
	@Suppress("UNCHECKED_CAST")
	open fun <T : LootTableSubProvider> addLootAction(type: LootType<T>, action: NonNullConsumer<T>) {
		specialLootActions.put(type, action as Consumer<LootTableSubProvider>)
	}

	/** 按上下文参数集合追加回调。使用本轮上下文查询注册表并提交掉落表。 */
	open fun addLootAction(set: ContextKeySet, action: Consumer<LootTableSubProvider.Context>) {
		lootActions.put(set, action)
	}

	private fun <T : LootTableSubProvider> getLootCreator(output: LootTableSubProvider.Context, type: LootType<T>): T {
		val creator = type.getLootCreator(output, parent) { tables ->
			for (action in specialLootActions[type]) action.accept(tables)
		}
		// NeoForge 分别为全局查询和模组输出引导条目，同一类型只需校验一次。
		if (creator is RegistrateLootTables) validators[type] = creator
		return creator
	}

	internal fun gather(entries: DatapackRegistryGatherer) {
		parent.genData(ProviderType.LOOT, this)
		val tables = buildList {
			for (type in lootTypes.values) {
				add(SubProviderEntry({ getLootCreator(it, type) }, type.getLootSet()))
			}
			for ((set, actions) in lootActions.asMap()) {
				add(SubProviderEntry({ output -> LootTableSubProvider { actions.forEach { it.accept(output) } } }, set))
			}
		}
		if (tables.isNotEmpty()) entries.add(Registries.LOOT_TABLE, LootTableProvider(emptySet(), tables))
	}

	internal fun validate(registries: HolderLookup.Provider) {
		if (validators.isEmpty()) return
		val tables = registries.lookupOrThrow(Registries.LOOT_TABLE)
		val problems = ProblemReporter.Collector()
		val validation = ValidationContextSource(problems)
		for (creator in validators.values) creator.validate(tables, validation)
		check(!problems.hasErrors()) { "Invalid loot tables for ${parent.modid}: ${problems.report}" }
		if (problems.hasAnyProblems()) {
			RegistrateLogger.datagen().warn(RegistrateLogger.modMessage("Loot table warnings: {}"), parent.modid, problems.report)
		}
	}

	companion object {
		private val lootTypes = Object2ObjectOpenHashMap<String, LootType<*>>()
	}
}
