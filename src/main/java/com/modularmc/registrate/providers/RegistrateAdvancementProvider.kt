package com.modularmc.registrate.providers

import com.modularmc.registrate.AbstractRegistrate
import com.modularmc.registrate.providers.core.ProviderType

import net.minecraft.advancements.Advancement
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.data.advancements.AdvancementSubProvider
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.neoforged.neoforge.common.conditions.ICondition

import java.util.Optional

/** 在原版进度引导期间收集模组进度，构建器直接使用本轮上下文提交进度和加载条件。 */
open class RegistrateAdvancementProvider(private val owner: AbstractRegistrate<*>, output: BootstrapContext<Advancement>) :
	AdvancementSubProvider(output),
	BootstrapContext<Advancement> by output {
	/** 执行本轮进度回调。注册和查询仅在回调内有效。 */
	override fun generate() = owner.genData(ProviderType.ADVANCEMENT, this)

	// Kotlin 的接口委托不转发 Java 默认方法。NeoForge 的默认实现会忽略条件并返回空查询。
	override fun register(key: ResourceKey<Advancement>, value: Advancement, vararg conditions: ICondition): Holder.Reference<Advancement> = output.register(key, value, *conditions)

	override fun <S : Any> holderLookup(key: ResourceKey<out Registry<out S>>): Optional<HolderLookup<S>> = output.holderLookup(key)

	/** 在进度生成回调中按注册键查询引用。缺少注册表或条目时抛出异常。 */
	open fun <T : Any> resolve(key: ResourceKey<T>): Holder<T> = lookup(key.registryKey()).getOrThrow(key)

	/** 为指定进度登记标题源文，返回可放入进度定义的翻译组件。[category] 用作命名空间。 */
	open fun title(category: String, name: String, title: String): MutableComponent = owner.addLang("advancements", Identifier.fromNamespaceAndPath(category, name), "title", title)

	/** 为指定进度登记说明源文，返回可放入进度定义的翻译组件。[category] 用作命名空间。 */
	open fun desc(category: String, name: String, desc: String): MutableComponent = owner.addLang("advancements", Identifier.fromNamespaceAndPath(category, name), "description", desc)
}
