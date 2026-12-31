package com.modularmc.registrate.util.entry

import com.modularmc.registrate.AbstractRegistrate

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.material.FlowingFluid
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.neoforged.neoforge.registries.DeferredHolder

import java.util.Optional
import java.util.function.Supplier

/** 单个流体的延迟引用。流体及其附属条目绑定后可以查询源状态、方块和桶。 */
open class FluidEntry<T : FlowingFluid>(owner: AbstractRegistrate<*>, delegate: DeferredHolder<Fluid, T>, private val block: Supplier<out LiquidBlock>?) : RegistryEntry<Fluid, T>(owner, delegate) {
	/** 返回此流体的源状态。流动状态通过流体的 [FlowingFluid.getFlowing] 获取。 */
	open fun getSource(): FluidState = get().source

	/** 返回构建器关联的液体方块，禁用方块时为空。 */
	open fun getBlock(): Optional<LiquidBlock> = Optional.ofNullable(block?.get())

	/** 按流体属性中的物品键查找桶，空气占位或未注册时为空。 */
	open fun getBucket(): Optional<Item> = BuiltInRegistries.ITEM.getOptional(get().bucket).filter { it !== Items.AIR }
}
