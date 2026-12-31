package com.modularmc.registrate.providers.loot

import com.modularmc.registrate.AbstractRegistrate

import net.minecraft.core.Holder
import net.minecraft.core.HolderGetter
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.data.worldgen.BootstrapContextAccess
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition

import java.util.function.Consumer
import java.util.stream.Stream
import javax.annotation.processing.Generated

/** 生成所属模组的实体掉落表，使用当前数据生成轮次的注册表查询。 */
open class RegistrateEntityLootTables(output: LootTableSubProvider.Context, private val parent: AbstractRegistrate<*>, private val callback: Consumer<RegistrateEntityLootTables>) :
	EntityLootSubProvider(FeatureFlags.REGISTRY.allFlags(), output),
	BootstrapContextAccess by output {
	/** 执行本轮实体掉落表的生成回调。 */
	override fun generate() {
		callback.accept(this)
	}

	/** 返回所属模组已注册的实体类型，供原版掉落表收集流程遍历。 */
	override fun getKnownEntityTypes(): Stream<Holder.Reference<EntityType<*>>> = parent.getAll<EntityType<*>, EntityType<*>>(Registries.ENTITY_TYPE).stream()
		.map { entityTypes.getOrThrow(it.key()) }

	/** 返回实体掉落表使用的物品注册表查询。 */
	fun itemLookup(): HolderGetter<Item> = items

	/** 返回实体掉落表使用的方块注册表查询。 */
	fun blockLookup(): HolderGetter<Block> = lookup(Registries.BLOCK)

	/** 返回实体掉落表使用的实体类型注册表查询。 */
	fun entityLookup(): HolderGetter<EntityType<*>> = entityTypes

	// GENERATED OVERRIDE START

	public override fun killedByFrog(): LootItemCondition.Builder = super.killedByFrog()

	/** Generated override to expose protected method: [EntityLootSubProvider.add]  */
	@Generated(
		value = ["com.modularmc.registrate.test.meta.UpdateEntityLootTables"],
		date = "Tue, 28 Apr 2026 01:45:14 GMT",
	)
	public override fun add(entityType: EntityType<*>, builder: LootTable.Builder) {
		super.add(entityType, builder)
	}

	/** Generated override to expose protected method: [EntityLootSubProvider.add]  */
	@Generated(
		value = ["com.modularmc.registrate.test.meta.UpdateEntityLootTables"],
		date = "Tue, 28 Apr 2026 01:45:14 GMT",
	)
	public override fun add(entityType: EntityType<*>, defaultLootTable: ResourceKey<LootTable>, builder: LootTable.Builder) {
		super.add(entityType, defaultLootTable, builder)
	}
	// GENERATED OVERRIDE END
}
