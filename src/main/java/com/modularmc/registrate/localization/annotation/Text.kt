package com.modularmc.registrate.localization.annotation

import com.modularmc.registrate.localization.MinecraftLocale

/** 声明类或字段的美式英语文本。键由 [TransKey] 或 [TransPrefix] 指定。 */
@TranslationBinding(MinecraftLocale.EN_US)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class EnUS(val value: String)

/** 声明类或字段的简体中文文本。键由 [TransKey] 或 [TransPrefix] 指定。 */
@TranslationBinding(MinecraftLocale.ZH_CN)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class ZhCN(val value: String)
