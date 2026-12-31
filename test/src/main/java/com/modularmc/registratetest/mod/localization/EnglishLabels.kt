package com.modularmc.registratetest.mod.localization

import com.modularmc.registrate.localization.annotation.EnUS
import com.modularmc.registrate.localization.annotation.TransKey
import com.modularmc.registrate.localization.annotation.TransPrefix
import com.modularmc.registrate.localization.annotation.VariantEnUS
import com.modularmc.registrate.localization.annotation.VariantZhCN
import com.modularmc.registrate.localization.annotation.ZhCN
import com.modularmc.registratetest.mod.TestMod

import net.minecraft.network.chat.Component

/** 用注解声明示例模组的电力状态变体和界面翻译键。 */
@TransPrefix(modId = TestMod.MOD_ID, namePrefix = "gui.testmod.power")
object EnglishLabels {
	@EnUS("Standby")
	@ZhCN("待机")
	@VariantEnUS("low", "Low power")
	@VariantZhCN("low", "低功率")
	@VariantEnUS("high", "High power")
	@VariantZhCN("high", "高功率")
	private const val standby = "gui.testmod.power.standby"

	@TransKey(DEFAULT_LABEL)
	@EnUS("Electric potential")
	const val DEFAULT_LABEL = "gui.testmod.kotlin_default_label"

	@TransKey(MENU_TITLE)
	@EnUS("Test Container")
	@ZhCN("测试容器")
	const val MENU_TITLE = "gui.testmod.container"

	@TransPrefix(modId = ChineseLocaleTestMod.MOD_ID)
	@ZhCN("停机")
	@EnUS("Shutdown")
	private const val shutdown = "gui.testmod.power.shutdown"
}

@TransPrefix(modId = TestMod.MOD_ID)
@TransKey("gui.testmod.controls")
@EnUS("Controls")
private object StandaloneLabels {
	@EnUS("Enable")
	private val ENABLE = Component.translatable("gui.testmod.enable")

	@TransPrefix(valuePrefix = "gui.testmod.tier.")
	@EnUS("Voltage tier: %s")
	private const val VOLTAGE_TIER = "voltage"

	@TransPrefix(namePrefix = "gui.testmod")
	@EnUS("Advanced")
	private val advanced = false

	@VariantEnUS("gui.testmod.controls.disabled", "Disabled")
	private val disabled = false
}
