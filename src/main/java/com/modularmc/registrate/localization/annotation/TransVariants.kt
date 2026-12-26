package com.modularmc.registrate.localization.annotation

/** 为 [value] 中的每个变体声明翻译键。键由 [keyPrefix] 和变体 ID 拼接。 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class TransVariants(val modId: String = "", val keyPrefix: String, val value: Array<Variant>, val namespace: String = "")
