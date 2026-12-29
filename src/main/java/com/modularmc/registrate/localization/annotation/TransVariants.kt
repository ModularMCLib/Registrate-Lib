package com.modularmc.registrate.localization.annotation

/** 为一组 [Variant] 指定公共属性。省略 [keyPrefix] 时继承 [TransPrefix]，显式前缀完整替换类前缀。 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class TransVariants(val modId: String = "", val keyPrefix: String = "", val value: Array<Variant>, val namespace: String = "")
