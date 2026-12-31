package com.modularmc.registratetest.gametests

import com.modularmc.registrate.providers.core.ProviderType
import com.modularmc.registratetest.mod.TestMod

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.world.item.BucketItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.SpawnEggItem
import net.minecraft.world.level.GameType
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.material.Fluid
import net.neoforged.testframework.DynamicTest
import net.neoforged.testframework.annotation.ForEachTest
import net.neoforged.testframework.annotation.TestHolder
import net.neoforged.testframework.gametest.EmptyTemplate
import net.neoforged.testframework.gametest.GameTest

/** 在游戏运行环境中覆盖注册条目、本地化和跨语言注册入口。 */
@ForEachTest(groups = ["registrate-runtime"])
object RegistrationRuntimeTests {
	/** 检查方块物品命名规则，以及有无方块和桶的流体引用。 */
	@JvmStatic
	@GameTest
	@EmptyTemplate(floor = true)
	@TestHolder(description = ["Ensure block item lang reuse and fluid optional helpers behave as expected"])
	fun ensureItemAndFluidHelpers(test: DynamicTest) {
		test.onGameTest { helper ->
			val mod = TestMod.instance()
			helper.assertValueEqual(
				mod.testblock.get().descriptionId,
				mod.testblockitem.asStack().item.descriptionId,
				"Block item should reuse the block description key",
			)
			val liquid = mod.testfluid.getBlock().orElseThrow()
			helper.assertTrue(liquid.fluid === mod.testfluid.get(), "Block matches its registered fluid")
			val light = liquid.defaultBlockState().getLightEmission(helper.level, helper.absolutePos(BlockPos.ZERO))
			helper.assertValueEqual(15, light, "Liquid block inherits the fluid light level")
			helper.assertTrue(mod.testfluid.getBucket().isEmpty, "No bucket for noBucket()")
			helper.assertTrue(mod.testfluid.getSource().isSourceOfType(mod.testfluid.get()), "Canonical source state")
			val flowing = mod.testfluid.get().getFlowing(4)
			helper.assertTrue(!flowing.isSource && flowing.type === mod.testfluid.get(), "Flowing and source states use the same fluid")
			helper.assertTrue(flowing.createLegacyBlock().block === liquid, "Flowing state uses the liquid block")
			val bucket = mod.testbucketfluid.getBucket().orElseThrow()
			helper.assertTrue(bucket is BucketItem && bucket.content === mod.testbucketfluid.get(), "Bucket holds its registered fluid")
			val supplierFluid = mod.kotlinEntries.supplierFluid
			helper.assertTrue(supplierFluid.getBlock().isEmpty && supplierFluid.getBucket().isEmpty, "No attachments when both are disabled")
			helper.assertTrue(
				mod.registrate().get<Fluid, Fluid>("test_supplier_fluid", Registries.FLUID).get() === supplierFluid.get(),
				"Fluid supplied through the short overload is registered",
			)
			helper.succeed()
		}
	}

	/** 检查示例模组中的 Java 和 Kotlin 注册是否由同一 Registrate 管理。 */
	@JvmStatic
	@GameTest
	@EmptyTemplate(floor = true)
	@TestHolder(description = ["Ensure Java and Kotlin registrations share the test mod's Registrate instance"])
	fun ensureAuxiliaryRegistrations(test: DynamicTest) {
		test.onGameTest { helper ->
			val mod = TestMod.instance()
			val kotlinEntries = mod.kotlinEntries
			helper.assertValueEqual("testmenu", mod.testmenu.id.path, "Menu registration path")
			val inventory = helper.makeMockPlayer(GameType.CREATIVE).inventory
			helper.assertTrue(mod.testmenu.create(1, inventory).type === mod.testmenu.get(), "Menu creation without extra data")
			helper.assertValueEqual("entity.testmod.testentity", mod.testentity.get().descriptionId, "Entity translation key")
			helper.assertTrue(
				SpawnEggItem.spawnsEntity(mod.testentitySpawnEgg.asStack(), mod.testentity.get()),
				"Spawn egg should resolve to the registered entity type",
			)
			helper.assertValueEqual("testitem", mod.testduplicatename.id.path, "Duplicate-name entity registration path")
			helper.assertValueEqual("testblockentity", kotlinEntries.standaloneBlockEntity.id.path, "Standalone block entity registration path")
			helper.assertValueEqual("testcustom", mod.testcustom.id.path, "Custom registry entry path")
			helper.assertValueEqual(
				"block.testmod.magic_item_model",
				kotlinEntries.magicItemModelTest.asStack().item.descriptionId,
				"Magic item-model block description key",
			)
			helper.assertTrue(
				mod.registrate().get<Block, Block>("magic_item_model", Registries.BLOCK) === kotlinEntries.magicItemModelTest,
				"Kotlin block accessible through the Java entry point's Registrate",
			)
			helper.succeed()
		}
	}

	/** 验证同名重复注册被拒绝，已提交的注册引用与元数据仍可读取。 */
	@JvmStatic
	@GameTest
	@EmptyTemplate(floor = true)
	@TestHolder(description = ["Reject duplicate registrations before replacing the original holder and its declarations"])
	fun rejectDuplicateItemWithoutReplacingMetadata(test: DynamicTest) {
		test.onGameTest { helper ->
			val mod = TestMod.instance()
			val metadata = mod.testitem.metadata()
			try {
				mod.registrate().item("testitem", ::Item).lang("Duplicate").register()
				throw AssertionError("Duplicate registration succeeded")
			} catch (error: IllegalArgumentException) {
				val message = error.message!!
				helper.assertTrue("testmod:testitem" in message && "minecraft:item" in message, "Duplicate diagnostic: $message")
			}

			helper.assertTrue(mod.registrate().get<Item, Item>("testitem", Registries.ITEM) === mod.testitem, "Original holder")
			helper.assertTrue(mod.testitem.metadata() === metadata, "Original entry metadata")
			helper.assertTrue(metadata.dataGenerators().any { it.type === ProviderType.ITEM_MODEL }, "Item model declaration")
			helper.assertTrue(mod.testcustom.metadata().dataGenerators().isEmpty(), "Custom registry metadata")
			helper.succeed()
		}
	}
}
