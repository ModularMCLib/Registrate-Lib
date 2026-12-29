package com.modularmc.registrate.localization.annotation

import com.modularmc.registrate.AbstractRegistrate
import com.modularmc.registrate.localization.LocalizationDeclaration
import com.modularmc.registrate.localization.MinecraftLocale
import com.modularmc.registrate.localization.TranslationKey
import com.modularmc.registrate.localization.TranslationSource
import com.modularmc.registrate.localization.TranslationSource.Kind.DECLARED
import com.modularmc.registrate.localization.resolution.TranslationRegistry

import net.neoforged.fml.ModList
import net.neoforged.fml.loading.modscan.ModAnnotation.EnumHolder
import net.neoforged.neoforgespi.language.ModFileScanData.AnnotationData

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet
import org.objectweb.asm.Type

import java.lang.annotation.ElementType
import java.util.EnumMap

/** 数据生成时从所属模组文件的 NeoForge 扫描结果中读取本地化声明。 */
internal object AnnotatedTranslations {
	private val trans = Type.getType(Trans::class.java)
	private val transPrefix = Type.getType(TransPrefix::class.java)
	private val transVariants = Type.getType(TransVariants::class.java)
	private val variant = Type.getType(Variant::class.java)
	private val repeatedVariants = Type.getType(Variant.Container::class.java)

	fun collect(owner: AbstractRegistrate<*>, locale: MinecraftLocale, registry: TranslationRegistry) {
		val modId = owner.modid
		val defaults = owner.localizationDefaultValues()
		val terminology = owner.terminology()
		val modFile = ModList.get().getModFileById(modId)
		val singleModFile = modFile.mods.size == 1

		fun add(namespace: String, key: String, values: Map<*, *>, location: String) {
			val declaration = LocalizationDeclaration(
				values["source"] as String,
				translations(values),
				defaults.domains,
				defaults.type,
				defaults.glossary,
				defaults.glossaryIds,
				defaults.unitIds,
			)
			registry.add(TranslationKey(namespace, key), locale, declaration, TranslationSource(DECLARED, location), terminology)
		}

		val annotations = modFile.file.scanResult.annotations
		val scopes = Object2ObjectOpenHashMap<Type, Map<*, *>>()
		// NeoForge 也会把容器内的注解单独列出。按引用排除这些条目，保留其他位置内容相同的独立声明。
		val nestedVariants = ReferenceOpenHashSet<Any>()
		for (annotation in annotations) {
			when (annotation.annotationType()) {
				transPrefix -> scopes[annotation.clazz()] = annotation.annotationData()
				transVariants, repeatedVariants -> (annotation.annotationData()["value"] as List<*>?)?.let { nestedVariants.addAll(it) }
			}
		}
		val fieldKeys = HashMap<Type, Map<String, String>>()
		for (annotation in annotations) {
			val type = annotation.annotationType()
			if (type != trans && type != transVariants && type != variant && type != repeatedVariants) continue
			val values = annotation.annotationData()
			if (type == variant && values in nestedVariants) continue
			val field = annotation.targetType() == ElementType.FIELD
			val scope = scopes[annotation.clazz()]
			val declaredModId = (values["modId"] as String?).orEmpty()
				.ifEmpty { (scope?.get("modId") as String?).orEmpty() }
			if (declaredModId.isEmpty()) {
				check(singleModFile) { "${annotation.location()} must declare modId because its file contains multiple mods" }
			} else if (declaredModId != modId) {
				continue
			}

			val explicitKey = values["key"] as String?
			val keyPrefix = (values["keyPrefix"] as String?).orEmpty()
			val absolutePrefix = keyPrefix.isNotEmpty() && (!field || '.' in keyPrefix.removeSuffix("."))
			val classScope = scope.takeIf { explicitKey == null && !absolutePrefix }
			val classNamePrefix = (classScope?.get("namePrefix") as String?).orEmpty()
			val classPrefix = classNamePrefix.ifEmpty { (classScope?.get("valuePrefix") as String?).orEmpty() }
			val namespace = (values["namespace"] as String?).orEmpty()
				.ifEmpty { (classScope?.get("namespace") as String?).orEmpty() }
				.ifEmpty { modId }
			val location = annotation.location()
			if (type == trans) {
				val key = explicitKey ?: run {
					check(field) { "@Trans $location must declare key" }
					val memberName = annotation.memberName()
					val fieldNamePrefix = (values["namePrefix"] as String?).orEmpty()
					val fieldValuePrefix = (values["valuePrefix"] as String?).orEmpty()
					val useFieldName = fieldNamePrefix.isNotEmpty() || (fieldValuePrefix.isEmpty() && classNamePrefix.isNotEmpty())
					val suffix = if (useFieldName) {
						memberName
					} else {
						val keys = fieldKeys.getOrPut(annotation.clazz()) {
							FieldTranslationKeys.read(modFile.file.findResource("${annotation.clazz().internalName}.class"))
						}
						val value = keys[memberName]
						check(!value.isNullOrEmpty()) {
							"@Trans $location requires a non-empty String constant or a field initialized by Component.translatable with a constant key"
						}
						value
					}
					val fieldKey = prefixed(fieldNamePrefix.ifEmpty { fieldValuePrefix }, suffix)
					prefixed(classPrefix, fieldKey)
				}
				add(namespace, key, values, "@Trans $location")
			} else {
				val prefix = if (keyPrefix.isEmpty()) classPrefix else prefixed(classPrefix, keyPrefix)
				val origin = if (type == transVariants) "@TransVariants" else "@Variant"
				fun addVariant(entry: Map<*, *>) {
					val id = entry["id"] as String
					add(namespace, prefixed(prefix, id), entry, "$origin $location [$id]")
				}
				if (type == variant) {
					addVariant(values)
				} else {
					val variants = checkNotNull(values["value"] as List<*>?) { "$origin $location must declare variants. Use @TransPrefix for field defaults." }
					for (entry in variants) addVariant(entry as Map<*, *>)
				}
			}
		}
	}

	private fun prefixed(prefix: String, suffix: String): String = when {
		prefix.isEmpty() -> suffix
		prefix.endsWith('.') -> "$prefix$suffix"
		else -> "$prefix.$suffix"
	}

	private fun AnnotationData.location(): String {
		val className = clazz().className
		return if (targetType() == ElementType.FIELD) "$className#${memberName()}" else className
	}

	private fun translations(values: Map<*, *>): Map<MinecraftLocale, String> {
		val translations = values["translations"] as List<*>?
		if (translations.isNullOrEmpty()) return emptyMap()
		val texts = EnumMap<MinecraftLocale, String>(MinecraftLocale::class.java)
		for (translation in translations) {
			translation as Map<*, *>
			val locale = MinecraftLocale.valueOf((translation["locale"] as EnumHolder).value())
			texts[locale] = translation["text"] as String
		}
		return texts
	}
}
