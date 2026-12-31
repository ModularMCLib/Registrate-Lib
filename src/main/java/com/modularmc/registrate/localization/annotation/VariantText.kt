package com.modularmc.registrate.localization.annotation

import com.modularmc.registrate.localization.MinecraftLocale

/** 声明 [TransPrefix] 下以 [id] 为后缀的美式英语文本。可在同一位置声明多个变体。 */
@TranslationBinding(MinecraftLocale.EN_US, TranslationTarget.VARIANT)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
@Repeatable
annotation class VariantEnUS(val id: String, val value: String)

/** 声明 [TransPrefix] 下以 [id] 为后缀的简体中文文本。各语言按 [id] 配对。 */
@TranslationBinding(MinecraftLocale.ZH_CN, TranslationTarget.VARIANT)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
@Repeatable
annotation class VariantZhCN(val id: String, val value: String)
