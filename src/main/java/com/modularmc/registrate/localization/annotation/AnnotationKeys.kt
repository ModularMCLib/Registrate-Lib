package com.modularmc.registrate.localization.annotation

import com.modularmc.registrate.localization.TranslationKey

import net.neoforged.neoforgespi.language.IModFileInfo
import net.neoforged.neoforgespi.language.ModFileScanData.AnnotationData

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import org.objectweb.asm.Type

import java.lang.annotation.ElementType

/** 同一个类或字段上的所有语言共用取键设置。 */
internal data class AnnotationSite(val type: Type, val field: String?) {
	override fun toString(): String = if (field == null) type.className else "${type.className}#$field"

	companion object {
		fun of(annotation: AnnotationData): AnnotationSite {
			val field = when (annotation.targetType()) {
				ElementType.TYPE -> null
				ElementType.FIELD -> annotation.memberName()
				else -> error("Unsupported translation target ${annotation.clazz().className}#${annotation.memberName()}")
			}
			return AnnotationSite(annotation.clazz(), field)
		}
	}
}

/** 一次收集期间共享前缀和按需读取的字段信息，不加载声明类。 */
internal class AnnotationKeys(private val modId: String, private val file: IModFileInfo) {
	private class Prefix(values: Map<String, *>) {
		val modId = (values["modId"] as String?).orEmpty()
		val namespace = (values["namespace"] as String?).orEmpty()
		val name = (values["namePrefix"] as String?).orEmpty()
		val prefix = name.ifEmpty { (values["valuePrefix"] as String?).orEmpty() }
	}

	private val prefixes = Object2ObjectOpenHashMap<AnnotationSite, Prefix>()
	private val explicit = Object2ObjectOpenHashMap<AnnotationSite, String>()
	private val fields = Object2ObjectOpenHashMap<Type, FieldTranslationKeys.Fields>()

	init {
		val prefix = Type.getType(TransPrefix::class.java)
		val key = Type.getType(TransKey::class.java)
		for (annotation in file.file.scanResult.annotations) {
			when (annotation.annotationType()) {
				prefix -> prefixes[AnnotationSite.of(annotation)] = Prefix(annotation.annotationData())
				key -> explicit[AnnotationSite.of(annotation)] = annotation.annotationData().getValue("value") as String
			}
		}
	}

	fun belongsToMod(site: AnnotationSite): Boolean {
		val declared = prefixes[site]?.modId.orEmpty().ifEmpty { prefixes[AnnotationSite(site.type, null)]?.modId.orEmpty() }
		if (declared.isNotEmpty()) return declared == modId
		check(file.mods.size == 1) { "$site must declare modId because its file contains multiple mods" }
		return true
	}

	fun resolve(site: AnnotationSite, target: TranslationTarget, id: String?): TranslationKey {
		val local = prefixes[site]
		val key = explicit[site]
		if (target == TranslationTarget.TEXT && key != null) {
			require(key.isNotBlank()) { "Empty @TransKey at $site" }
			return TranslationKey(local?.namespace.orEmpty().ifEmpty { modId }, key)
		}

		val parent = if (site.field == null) null else prefixes[AnnotationSite(site.type, null)]
		val namespace = local?.namespace.orEmpty().ifEmpty { parent?.namespace.orEmpty() }.ifEmpty { modId }
		val outer = parent?.prefix.orEmpty()
		val inner = local?.prefix.orEmpty()
		val prefix = if (inner.isEmpty()) outer else prefixed(outer, inner)
		val useName = if (inner.isEmpty()) !parent?.name.isNullOrEmpty() else !local?.name.isNullOrEmpty()
		val value = when (target) {
			TranslationTarget.TEXT -> {
				val field = checkNotNull(site.field) { "$site requires @TransKey on a class" }
				val suffix = if (useName) field else fieldData(site.type).keys[field]
				check(!suffix.isNullOrEmpty()) { "$site requires a non-empty String constant, Component.translatable with a constant key, namePrefix or @TransKey" }
				prefixed(prefix, suffix)
			}

			TranslationTarget.ENUM -> {
				check(useName && prefix.isNotBlank()) { "Missing @TransPrefix(namePrefix) at $site" }
				val field = site.field
				check(field != null && field in fieldData(site.type).enumConstants) { "$site must be an enum constant" }
				enumKey(prefix, field)
			}

			TranslationTarget.VARIANT -> prefixed(prefix, checkNotNull(id))
		}
		return TranslationKey(namespace, value)
	}

	private fun fieldData(type: Type) = fields.getOrPut(type) {
		val resource = "${type.internalName}.class"
		val stream = checkNotNull(file.file.contents.openFile(resource)) {
			"Could not find $resource in ${file.file.fileName}"
		}
		stream.use(FieldTranslationKeys::read)
	}
}
