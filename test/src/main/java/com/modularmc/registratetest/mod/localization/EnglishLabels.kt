package com.modularmc.registratetest.mod.localization

import com.modularmc.registrate.localization.MinecraftLocale
import com.modularmc.registrate.localization.annotation.Trans
import com.modularmc.registrate.localization.annotation.TransPrefix
import com.modularmc.registrate.localization.annotation.TransVariants
import com.modularmc.registrate.localization.annotation.Translation
import com.modularmc.registrate.localization.annotation.Variant
import com.modularmc.registratetest.mod.TestMod

import net.minecraft.network.chat.Component

/** 用注解声明示例模组的电力状态变体和界面翻译键。 */
@TransPrefix(modId = TestMod.MOD_ID, namePrefix = "gui.testmod.power")
@TransVariants(
	keyPrefix = "gui.testmod.power.",
	value = [
		Variant(id = "low", source = "Low power", translations = [Translation(MinecraftLocale.ZH_CN, "低功率")]),
		Variant(id = "high", source = "High power", translations = [Translation(MinecraftLocale.ZH_CN, "高功率")]),
	],
)
object EnglishLabels {
	@Trans(source = "Standby", translations = [Translation(MinecraftLocale.ZH_CN, "待机")])
	private const val standby = "gui.testmod.power.standby"

	@Trans(
		key = DEFAULT_LABEL,
		source = "Electric potential",
	)
	const val DEFAULT_LABEL = "gui.testmod.kotlin_default_label"

	@Trans(
		key = MENU_TITLE,
		source = "Test Container",
		translations = [Translation(MinecraftLocale.ZH_CN, "测试容器")],
	)
	const val MENU_TITLE = "gui.testmod.container"

	@Trans(
		modId = ChineseLocaleTestMod.MOD_ID,
		source = "停机",
		translations = [Translation(MinecraftLocale.EN_US, "Shutdown")],
	)
	private const val shutdown = "gui.testmod.power.shutdown"
}

@TransPrefix(modId = TestMod.MOD_ID)
@Trans(key = "gui.testmod.controls", source = "Controls")
private object StandaloneLabels {
	@Trans(source = "Enable")
	private val ENABLE = Component.translatable("gui.testmod.enable")

	@Trans(valuePrefix = "gui.testmod.tier.", source = "Voltage tier: %s")
	private const val VOLTAGE_TIER = "voltage"

	@Trans(namePrefix = "gui.testmod", source = "Advanced")
	private val advanced = false

	@TransVariants(keyPrefix = "gui.testmod.controls", value = [Variant(id = "disabled", source = "Disabled")])
	private val disabled = false
}
