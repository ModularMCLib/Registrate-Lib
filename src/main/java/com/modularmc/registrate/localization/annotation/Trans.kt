package com.modularmc.registrate.localization.annotation

/**
 * 声明一个翻译键。字段省略 [key] 时，[namePrefix] 拼接字段名，[valuePrefix] 拼接从字段值取得的键。
 * 字段未指定取键方式时可使用类上的 [TransPrefix] 或 [TransVariants]。
 * 按值取键支持编译期 String 常量和用常量键直接初始化的 `Component.translatable` 字段。
 * 未指定前缀时直接使用从字段值取得的键。字段省略 [modId] 时继承声明类的本地化 modId，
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
