package com.modularmc.registrate.localization.annotation

/**
 * 为类及其字段上的本地化注解提供默认模组 ID。
 * 字段省略键和前缀时可使用 [namePrefix] 加 JVM 字段名，或使用 [valuePrefix] 加从字段值取得的键。
 * 同时填写两个前缀时优先使用 [namePrefix]。
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS)
annotation class TransPrefix(val modId: String = "", val namePrefix: String = "", val valuePrefix: String = "", val namespace: String = "")
