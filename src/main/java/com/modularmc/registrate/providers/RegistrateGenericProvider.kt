package com.modularmc.registrate.providers

import com.modularmc.registrate.providers.core.ProviderType
import com.modularmc.registrate.providers.core.RegistrateProvider

import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.neoforged.fml.LogicalSide

import org.jetbrains.annotations.ApiStatus

import java.util.concurrent.CompletableFuture

/** 通过模组回调创建并运行一组自定义数据提供器。每轮生成都会重新收集子任务。 */
class RegistrateGenericProvider @ApiStatus.Internal constructor(private val context: ProviderType.Context<RegistrateGenericProvider>, private val side: LogicalSide) : RegistrateProvider {
	private val generators = ArrayList<Generator>()

	/** 在本轮生成回调中追加一个子任务工厂，并返回当前提供器。 */
	fun add(generator: Generator) = apply { generators.add(generator) }

	/** 返回创建提供器时配置的逻辑侧。 */
	override fun getSide(): LogicalSide = side

	/** 重新收集子任务，使用同一输出和注册表上下文执行它们，并等待全部完成。 */
	override fun run(cache: CachedOutput): CompletableFuture<*> {
		generators.clear()
		context.parent.genData(context.type, this)
		val runs = Array(generators.size) { generators[it].generate(context).run(cache) }
		return CompletableFuture.allOf(*runs)
	}

	/** 返回含有逻辑侧的任务名称，供数据生成日志显示。 */
	override fun getName(): String = "generic_${side.name.lowercase()}_provider"

	/** 在数据生成阶段使用当前逻辑侧的输出位置和本轮完整的注册表查询创建子任务。 */
	fun interface Generator {
		/** 从本轮 [context] 创建非空的提供器，交由当前批次运行，构造异常会终止本轮生成。 */
		fun generate(context: ProviderType.Context<RegistrateGenericProvider>): DataProvider
	}
}
