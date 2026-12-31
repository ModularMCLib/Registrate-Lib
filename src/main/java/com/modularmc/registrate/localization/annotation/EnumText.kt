@file:JvmName("EnumText")

package com.modularmc.registrate.localization.annotation

import com.modularmc.registrate.localization.MinecraftLocale

import java.util.Locale

/** 为 [TransPrefix.namePrefix] 下的枚举常量声明美式英语文本。 */
@TranslationBinding(MinecraftLocale.EN_US, TranslationTarget.ENUM)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FIELD)
annotation class EnumEnUS(val value: String)

/** 为 [TransPrefix.namePrefix] 下的枚举常量声明简体中文文本。 */
@TranslationBinding(MinecraftLocale.ZH_CN, TranslationTarget.ENUM)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FIELD)
annotation class EnumZhCN(val value: String)

/** 运行时与数据生成共用的枚举翻译键。传入公共前缀和枚举常量的原始名称，大小写转换与系统语言无关。 */
fun enumKey(prefix: String, name: String): String = prefixed(prefix, name.lowercase(Locale.ROOT))
