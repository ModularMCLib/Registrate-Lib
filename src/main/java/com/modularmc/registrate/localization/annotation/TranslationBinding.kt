package com.modularmc.registrate.localization.annotation

import com.modularmc.registrate.localization.MinecraftLocale

/**
 * 在注解定义上绑定语言和取键方式，DataGen 自动发现并读取用法。
 * 语言注解至少保留到字节码，使用必填的 String 参数 `value`，变体另需必填的 String 参数 `id`。
 * 每组声明应包含所属模组的源语言，其他语言可省略。
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS)
annotation class TranslationBinding(val locale: MinecraftLocale, val target: TranslationTarget = TranslationTarget.TEXT)

/** [TranslationBinding] 对应的取键方式。 */
enum class TranslationTarget {
	/** 使用 [TransKey]，或按 [TransPrefix] 的规则取字段名或字段值。 */
	TEXT,

	/** 使用枚举常量名的小写形式作后缀，见 [enumKey]。 */
	ENUM,

	/** 将同一位置的各语言声明按 `id` 配对，并用它作后缀。 */
	VARIANT,
}
