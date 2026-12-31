package com.modularmc.registrate.builders

import com.modularmc.registrate.AbstractRegistrate
import com.modularmc.registrate.builders.base.AbstractBuilder
import com.modularmc.registrate.builders.base.BuilderCallback
import com.modularmc.registrate.internal.event.OneTimeEventReceiver.Companion.addModListener
import com.modularmc.registrate.internal.util.RegistrateDistExecutor.unsafeRunWhenOn
import com.modularmc.registrate.localization.LocalizationDeclaration
import com.modularmc.registrate.providers.core.ProviderType
import com.modularmc.registrate.util.entry.FluidEntry
import com.modularmc.registrate.util.nullness.NonNullBiConsumer
import com.modularmc.registrate.util.nullness.NonNullBiFunction
import com.modularmc.registrate.util.nullness.NonNullConsumer
import com.modularmc.registrate.util.nullness.NonNullSupplier

import net.minecraft.client.data.models.model.ModelTemplates
import net.minecraft.client.data.models.model.TextureMapping
import net.minecraft.client.renderer.block.FluidModel
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.core.dispenser.DispenseBehaviorIds
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey
import net.minecraft.world.item.BucketItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.material.FlowingFluid
import net.minecraft.world.level.material.Fluid
import net.neoforged.api.distmarker.Dist
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import net.neoforged.neoforge.fluids.BaseFlowingFluid
import net.neoforged.neoforge.registries.DeferredHolder

import com.google.common.annotations.Beta

import java.util.function.Consumer
import java.util.function.Supplier

/** 注册单个流体及其可选的液体方块、桶和客户端模型。源和流动形态由同一流体的状态表示。 */
open class FluidBuilder<T : FlowingFluid, P : Any>(owner: AbstractRegistrate<*>, parent: P, name: String, callback: BuilderCallback, private val factory: FluidFactory<T>) :
	AbstractBuilder<Fluid, T, P, FluidBuilder<T, P>>(owner, parent, name, callback, Registries.FLUID) {
	/** 自定义流体的构造入口。流体先于方块注册，工厂必须保留方块供应器并延迟取值。 */
	fun interface FluidFactory<T : FlowingFluid> {
		/** 在流体注册事件中使用配置后的 [properties] 创建流体。禁用方块时 [block] 为空，构造异常将中止注册。 */
		fun create(properties: Fluid.Properties, block: Supplier<out LiquidBlock>?): T
	}

	private lateinit var fluidModel: NonNullSupplier<Supplier<FluidModel.Unbaked>>
	private var blockParticleTexture: Material? = null
	private lateinit var clientExtensionFactory: NonNullSupplier<Supplier<IClientFluidExtensions>>
	private var defaultBlock: Boolean? = null
	private var defaultBucket: Boolean? = null
	private var block: NonNullSupplier<out LiquidBlock>? = null
	private var properties = NonNullConsumer.noop<Fluid.Properties>()

	/** 为当前流体登记客户端扩展。内层供应器仅在客户端的扩展注册事件中取值。 */
	open fun clientExtension(clientExtension: NonNullSupplier<Supplier<IClientFluidExtensions>>): FluidBuilder<T, P> {
		if (!this::clientExtensionFactory.isInitialized) {
			unsafeRunWhenOn(Dist.CLIENT) { Runnable { registerClientExtension() } }
		}
		clientExtensionFactory = clientExtension
		return this
	}

	/**
	 * 设置流体的静止和流动纹理，并将静止纹理用于方块粒子。
	 */
	open fun model(stillTexture: Identifier, flowingTexture: Identifier): FluidBuilder<T, P> {
		unsafeRunWhenOn(Dist.CLIENT) {
			Runnable {
				val still = Material(stillTexture)
				val flowing = Material(flowingTexture)
				blockParticleTexture = still
				model { Supplier { FluidModel.Unbaked(still, flowing, null, null) } }
			}
		}
		return this
	}

	/** 设置流体模型的取值器。首次设置时在客户端挂接模型注册，后续调用会替换模型定义。 */
	open fun model(model: NonNullSupplier<Supplier<FluidModel.Unbaked>>): FluidBuilder<T, P> {
		if (!this::fluidModel.isInitialized) {
			unsafeRunWhenOn(Dist.CLIENT) { Runnable { registerModel() } }
		}
		fluidModel = model
		return this
	}

	protected open fun registerModel() {
		onRegister { fluid ->
			// 每次资源重载都要重新烘焙模型。
			owner.modEventBus!!.addListener { event: RegisterFluidModelsEvent ->
				event.register(fluid, fluidModel.get().get())
			}
		}
	}

	protected open fun registerClientExtension() {
		addModListener(owner, RegisterClientExtensionsEvent::class.java) { event ->
			event.registerFluid(clientExtensionFactory.get().get(), entry)
		}
	}

	/** 在注册时按声明顺序配置原版流体属性和 NeoForge 扩展属性。 */
	open fun properties(cons: NonNullConsumer<Fluid.Properties>): FluidBuilder<T, P> {
		properties = properties.andThen(cons)
		return this
	}

	/** 从注册路径推导默认名称，使用流体的描述键。 */
	open fun defaultLang(): FluidBuilder<T, P> = defaultLang({ it.descriptionId }, name)

	/** 使用流体的描述键声明源文本及显式译文。 */
	open fun localization(configure: Consumer<LocalizationDeclaration.Builder>): FluidBuilder<T, P> = localization({ it.descriptionId }, configure)

	/** 为此流体指定源语言名称。 */
	open fun lang(name: String): FluidBuilder<T, P> = lang({ it.descriptionId }, name)

	/**
	 * 为流体启用标准 [LiquidBlock]。需要自定义属性时可用 [block] 取得构建器。
	 *
	 * @return 当前构建器
	 * @throws IllegalStateException 已设置过液体方块或禁用液体方块
	 */
	open fun defaultBlock(): FluidBuilder<T, P> {
		check(this.defaultBlock == null) { "Cannot set a default block after a custom block has been created" }
		this.defaultBlock = true
		return this
	}

	/** 创建标准液体方块的构建器。 */
	open fun block() = block(::LiquidBlock)

	/** 用当前流体和方块属性创建自定义液体方块。每个流体只能绑定一个方块。 */
	open fun <B : LiquidBlock> block(factory: NonNullBiFunction<T, BlockBehaviour.Properties, out B>): BlockBuilder<B, FluidBuilder<T, P>> {
		check(defaultBlock != false) { "Only one call to block/noBlock per builder allowed" }
		defaultBlock = false
		val fluid = asSupplier()
		val builder = owner.block(this, name) { factory.apply(fluid.get(), it) }
			.initialProperties { Blocks.WATER }
			.properties { properties ->
				val light = fluid.get().lightEmission
				properties.noLootTable().lightLevel { light }
			}
			.blockstate {
				NonNullBiConsumer { ctx, prov ->
					val particle = blockParticleTexture
					if (particle != null) {
						prov.generateWithTemplate(ctx.get(), ModelTemplates.PARTICLE_ONLY, TextureMapping.particle(particle))
					} else {
						prov.createNonTemplateModelBlock(ctx.get())
					}
				}
			}
		block = builder.asSupplier()
		return builder
	}

	/** 关闭默认流体方块。与其他方块配置入口互斥，重复关闭会抛出 [IllegalStateException]。 */
	@Beta
	open fun noBlock(): FluidBuilder<T, P> {
		check(this.defaultBlock != false) { "Only one call to block/noBlock per builder allowed" }
		this.defaultBlock = false
		return this
	}

	/**
	 * 为流体启用标准 [BucketItem]。需要自定义物品时可用 [bucket] 取得构建器。
	 *
	 * @return 当前构建器
	 * @throws IllegalStateException 已设置过桶物品或禁用桶物品
	 */
	open fun defaultBucket(): FluidBuilder<T, P> {
		check(this.defaultBucket == null) { "Cannot set a default bucket after a custom bucket has been created" }
		defaultBucket = true
		return this
	}

	/** 创建标准流体桶的构建器。 */
	open fun bucket() = bucket(::BucketItem)

	/** 创建自定义流体桶，通过物品注册键关联流体，无需在流体注册时读取桶实例。 */
	open fun <I : BucketItem> bucket(factory: NonNullBiFunction<T, Item.Properties, out I>): ItemBuilder<I, FluidBuilder<T, P>> {
		check(defaultBucket != false) { "Only one call to bucket/noBucket per builder allowed" }
		defaultBucket = false
		val fluid = asSupplier()
		val builder = owner.item(this, "${name}_bucket") { factory.apply(fluid.get(), it) }
			.properties { it.craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET) }
			.model { NonNullBiConsumer { ctx, prov -> prov.generateFluidBucket(ctx.entry, fluid.get()) } }
		val key = builder.resourceKey
		properties { it.bucketItem(key) }
		return builder
	}

	/** 关闭默认桶物品。与其他桶配置入口互斥，重复关闭会抛出 [IllegalStateException]。 */
	@Beta
	open fun noBucket(): FluidBuilder<T, P> {
		check(this.defaultBucket != false) { "Only one call to bucket/noBucket per builder allowed" }
		this.defaultBucket = false
		return this
	}

	/** 将流体加入指定标签，源和流动状态共用同一条目。 */
	@SafeVarargs
	fun tag(vararg tags: TagKey<Fluid>): FluidBuilder<T, P> = tag(ProviderType.FLUID_TAGS, *tags)

	/** 从本轮生成配置中移除指定标签。 */
	@SafeVarargs
	fun removeTag(vararg tags: TagKey<Fluid>): FluidBuilder<T, P> = removeTag(ProviderType.FLUID_TAGS, *tags)

	override fun createEntry(): T = factory.create(Fluid.Properties.of().also(properties::accept), block)

	/** 提交流体及启用的默认附属条目。 */
	override fun register(): FluidEntry<T> {
		if (defaultBlock == true) block().register()
		if (defaultBucket == true) bucket().register()
		return super.register() as FluidEntry<T>
	}

	override fun createEntryWrapper(delegate: DeferredHolder<Fluid, T>) = FluidEntry(owner, delegate, block)

	companion object {
		/** 创建默认启用液体方块、桶和语言生成的标准流体。 */
		@JvmStatic
		fun <P : Any> create(owner: AbstractRegistrate<*>, parent: P, name: String, callback: BuilderCallback) = create(owner, parent, name, callback, ::BaseFlowingFluid)

		/** 使用自定义工厂创建构建器，附属条目在提交前仍可修改或关闭。 */
		@JvmStatic
		fun <T : FlowingFluid, P : Any> create(owner: AbstractRegistrate<*>, parent: P, name: String, callback: BuilderCallback, factory: FluidFactory<T>) =
			FluidBuilder(owner, parent, name, callback, factory).defaultLang().defaultBlock().defaultBucket()
	}
}
