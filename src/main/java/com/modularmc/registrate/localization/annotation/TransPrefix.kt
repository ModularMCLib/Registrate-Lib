package com.modularmc.registrate.localization.annotation

/**
 * 同一位置的语言注解共享模组、输出命名空间和键前缀。字段设置优先于类级默认值。
 * 普通字段按 [namePrefix] 取原始字段名，按 [valuePrefix] 取常量值或组件键，前者优先。
 * 枚举常量使用 [namePrefix] 和小写常量名，变体使用自己的 id。
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class TransPrefix(val modId: String = "", val namePrefix: String = "", val valuePrefix: String = "", val namespace: String = "")

/** 为同一位置的普通语言注解指定完整键。跳过前缀拼接和字段读取，不影响类下的字段或同位置的变体。 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class TransKey(val value: String)

internal fun prefixed(prefix: String, suffix: String): String = when {
	prefix.isEmpty() -> suffix
	prefix.endsWith('.') -> "$prefix$suffix"
	else -> "$prefix.$suffix"
}
