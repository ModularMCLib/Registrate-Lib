package com.modularmc.registrate.localization.annotation

/**
 * 声明一个翻译键。字段省略 [key] 时依次拼接类级前缀、字段前缀和后缀。
 * [namePrefix] 使用字段名作后缀，[valuePrefix] 使用字段值。字段省略前缀时由 [TransPrefix] 决定后缀来源。
 * 按值取键支持编译期 String 常量和用常量键直接初始化的 `Component.translatable` 字段。
 * 两级均未指定前缀时直接使用从字段值取得的键。字段省略 [modId] 时使用 [TransPrefix.modId]，
 * 模组文件只声明一个模组时也可以省略。
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class Trans(
	val modId: String = "",
	val key: String = "",
	val source: String,
	val namespace: String = "",
	val translations: Array<Translation> = [],
	val namePrefix: String = "",
	val valuePrefix: String = "",
)
