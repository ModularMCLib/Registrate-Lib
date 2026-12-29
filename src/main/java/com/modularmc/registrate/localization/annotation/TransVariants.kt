package com.modularmc.registrate.localization.annotation

/**
 * 为一组 [Variant] 指定公共属性。省略 [keyPrefix] 时继承 [TransPrefix]。
 * 字段上的单段前缀接在类前缀后，并默认继承类命名空间。末尾的点不计入分段。
 * 字段上的多段前缀和类上显式指定的非空前缀均为完整前缀，命名空间默认取所属模组 ID。
 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class TransVariants(val modId: String = "", val keyPrefix: String = "", val value: Array<Variant>, val namespace: String = "")
