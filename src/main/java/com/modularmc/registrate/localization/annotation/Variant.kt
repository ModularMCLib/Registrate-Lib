package com.modularmc.registrate.localization.annotation

/** 可在类或字段上重复声明。用 [id] 作为 [TransPrefix] 下的后缀，无前缀时 [id] 即完整键。 */
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
@JvmRepeatable(Variant.Container::class)
annotation class Variant(val id: String, val source: String, val translations: Array<Translation> = []) {
	/** Kotlin 将重复声明写入首个参数，不能复用以 modId 开头的 [TransVariants]。 */
	@Retention(AnnotationRetention.BINARY)
	@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
	annotation class Container(val value: Array<Variant>)
}
