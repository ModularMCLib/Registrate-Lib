package com.modularmc.registrate.localization.annotation

/**
 * 为类及其字段上的本地化注解提供默认模组 ID，并为 [Trans] 字段和 [Variant] 提供公共键前缀。
 * 变体始终使用 [Variant.id] 作后缀。字段上的单段 [TransVariants.keyPrefix] 会接在公共前缀后。
 * [namePrefix] 默认使用 JVM 字段名作后缀，[valuePrefix] 默认使用字段值。
 * 同时填写两个前缀时优先使用 [namePrefix]。字段前缀可补充类前缀，并决定使用哪一种后缀。
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS)
annotation class TransPrefix(val modId: String = "", val namePrefix: String = "", val valuePrefix: String = "", val namespace: String = "")
