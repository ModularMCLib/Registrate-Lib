// 保留 Java 调用方访问父类受保护静态方法的公共转发方法。
@file:Suppress("ACCIDENTAL_OVERRIDE")

package com.modularmc.registrate.providers.loot

import com.modularmc.registrate.AbstractRegistrate

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer
import net.minecraft.world.level.storage.loot.functions.FunctionUserBuilder
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider

import java.util.function.Consumer

/** 生成所属模组的方块掉落表，使用当前数据生成轮次的注册表查询。 */
open class RegistrateBlockLootTables(provider: HolderLookup.Provider, private val parent: AbstractRegistrate<*>, private val callback: Consumer<RegistrateBlockLootTables>) :
	BlockLootSubProvider(mutableSetOf<Item>(), FeatureFlags.REGISTRY.allFlags(), provider),
	RegistrateLootTables {
	private val itemLookup = registries.lookupOrThrow(Registries.ITEM)
	private val blockLookup = registries.lookupOrThrow(Registries.BLOCK)
	private val entityLookup = registries.lookupOrThrow(Registries.ENTITY_TYPE)

	/** 执行本轮方块掉落表的生成回调。 */
	override fun generate() {
		callback.accept(this)
	}

	/** 返回所属模组提交且已注册的方块，供原版掉落表收集流程遍历。 */
	override fun getKnownBlocks(): Iterable<Block> = parent.getAll<Block, Block>(Registries.BLOCK).map { it.get() }

	/** 返回方块掉落表生成时使用的注册表查询集合。 */
	fun getRegistries(): HolderLookup.Provider = registries

	/** 返回方块掉落表使用的物品注册表查询。 */
	fun itemLookup(): HolderLookup<Item> = itemLookup

	/** 返回方块掉落表使用的方块注册表查询。 */
	fun blockLookup(): HolderLookup<Block> = blockLookup

	/** 返回方块掉落表使用的实体类型注册表查询。 */
	fun entityLookup(): HolderLookup<EntityType<*>> = entityLookup

	public override fun <T : FunctionUserBuilder<T>> applyExplosionDecay(item: ItemLike, functionBuilder: FunctionUserBuilder<T>): T = super.applyExplosionDecay<T>(item, functionBuilder)

	public override fun <T : ConditionUserBuilder<T>> applyExplosionCondition(item: ItemLike, conditionBuilder: ConditionUserBuilder<T>): T = super.applyExplosionCondition<T>(item, conditionBuilder)

	public override fun createSilkTouchDispatchTable(block: Block, builder: LootPoolEntryContainer.Builder<*>): LootTable.Builder = super.createSilkTouchDispatchTable(block, builder)

	public override fun createShearsDispatchTable(block: Block, builder: LootPoolEntryContainer.Builder<*>): LootTable.Builder = super.createShearsDispatchTable(block, builder)

	public override fun createSilkTouchOrShearsDispatchTable(block: Block, builder: LootPoolEntryContainer.Builder<*>): LootTable.Builder = super.createSilkTouchOrShearsDispatchTable(block, builder)

	public override fun createSingleItemTableWithSilkTouch(block: Block, item: ItemLike): LootTable.Builder = super.createSingleItemTableWithSilkTouch(block, item)

	public override fun createSingleItemTable(item: ItemLike, count: NumberProvider): LootTable.Builder = super.createSingleItemTable(item, count)

	public override fun createSingleItemTableWithSilkTouch(block: Block, item: ItemLike, count: NumberProvider): LootTable.Builder = super.createSingleItemTableWithSilkTouch(block, item, count)

	public override fun createSilkTouchOnlyTable(item: ItemLike): LootTable.Builder = super.createSilkTouchOnlyTable(item)

	public override fun createPotFlowerItemTable(item: ItemLike): LootTable.Builder = super.createPotFlowerItemTable(item)

	public override fun createSlabItemTable(block: Block): LootTable.Builder = super.createSlabItemTable(block)

	public override fun createNameableBlockEntityTable(block: Block): LootTable.Builder = super.createNameableBlockEntityTable(block)

	public override fun createShulkerBoxDrop(block: Block): LootTable.Builder = super.createShulkerBoxDrop(block)

	public override fun createCopperOreDrops(block: Block): LootTable.Builder = super.createCopperOreDrops(block)

	public override fun createLapisOreDrops(block: Block): LootTable.Builder = super.createLapisOreDrops(block)

	public override fun createRedstoneOreDrops(block: Block): LootTable.Builder = super.createRedstoneOreDrops(block)

	public override fun createBannerDrop(block: Block): LootTable.Builder = super.createBannerDrop(block)

	public override fun createBeeNestDrop(block: Block): LootTable.Builder = super.createBeeNestDrop(block)

	public override fun createBeeHiveDrop(block: Block): LootTable.Builder = super.createBeeHiveDrop(block)

	public override fun createCaveVinesDrop(block: Block): LootTable.Builder = super.createCaveVinesDrop(block)

	public override fun createOreDrop(block: Block, item: Item): LootTable.Builder = super.createOreDrop(block, item)

	public override fun createMushroomBlockDrop(block: Block, item: ItemLike): LootTable.Builder = super.createMushroomBlockDrop(block, item)

	public override fun createGrassDrops(block: Block): LootTable.Builder = super.createGrassDrops(block)

	public override fun createMultifaceBlockDrops(block: Block, builder: LootItemCondition.Builder): LootTable.Builder = super.createMultifaceBlockDrops(block, builder)

	public override fun createLeavesDrops(leavesBlock: Block, saplingBlock: Block, vararg chances: Float): LootTable.Builder = super.createLeavesDrops(leavesBlock, saplingBlock, *chances)

	public override fun createOakLeavesDrops(oakLeavesBlock: Block, saplingBlock: Block, vararg chances: Float): LootTable.Builder = super.createOakLeavesDrops(oakLeavesBlock, saplingBlock, *chances)

	public override fun createMangroveLeavesDrops(block: Block): LootTable.Builder = super.createMangroveLeavesDrops(block)

	public override fun createCropDrops(cropBlock: Block, grownCropItem: Item, seedsItem: Item, dropGrownCropCondition: LootItemCondition.Builder): LootTable.Builder =
		super.createCropDrops(cropBlock, grownCropItem, seedsItem, dropGrownCropCondition)

	public override fun createDoublePlantShearsDrop(sheared: Block): LootTable.Builder = super.createDoublePlantShearsDrop(sheared)

	public override fun createDoublePlantWithSeedDrops(block: Block, sheared: Block): LootTable.Builder = super.createDoublePlantWithSeedDrops(block, sheared)

	public override fun createCandleDrops(candleBlock: Block): LootTable.Builder = super.createCandleDrops(candleBlock)

	public override fun createPetalsDrops(petalBlock: Block): LootTable.Builder = super.createPetalsDrops(petalBlock)

	public override fun addNetherVinesDropTable(vines: Block, plant: Block) = super.addNetherVinesDropTable(vines, plant)

	public override fun createDoorTable(doorBlock: Block): LootTable.Builder = super.createDoorTable(doorBlock)

	public override fun dropPottedContents(flowerPot: Block) = super.dropPottedContents(flowerPot)

	public override fun otherWhenSilkTouch(block: Block, other: Block) = super.otherWhenSilkTouch(block, other)

	public override fun dropOther(block: Block, item: ItemLike) = super.dropOther(block, item)

	public override fun dropWhenSilkTouch(block: Block) = super.dropWhenSilkTouch(block)

	public override fun dropSelf(block: Block) = super.dropSelf(block)

	public override fun add(block: Block, builder: LootTable.Builder) = super.add(block, builder)

	companion object {
		@JvmStatic
		fun createShearsOnlyDrop(item: ItemLike): LootTable.Builder = BlockLootSubProvider.createShearsOnlyDrop(item)

		@JvmStatic
		fun createCandleCakeDrops(candleCakeBlock: Block): LootTable.Builder = BlockLootSubProvider.createCandleCakeDrops(candleCakeBlock)
	}
}
