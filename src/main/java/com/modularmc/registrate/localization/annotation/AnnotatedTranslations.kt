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

import org.objectweb.asm.Type

import java.lang.annotation.ElementType
import java.util.EnumMap

/** 数据生成时从所属模组文件的 NeoForge 扫描结果中读取本地化声明。 */
internal object AnnotatedTranslations {
	private val trans = Type.getType(Trans::class.java)
	private val transPrefix = Type.getType(TransPrefix::class.java)
	private val transVariants = Type.getType(TransVariants::class.java)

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
		val classDeclarations = annotations.asSequence()
			.filter { it.targetType() == ElementType.TYPE && (it.annotationType() == trans || it.annotationType() == transPrefix || it.annotationType() == transVariants) }
			.groupBy { it.clazz() }
		val fieldKeys = HashMap<Type, Map<String, String>>()
		for (annotation in annotations) {
			val type = annotation.annotationType()
			if (type != trans && type != transVariants) continue
			val values = annotation.annotationData()
			val field = annotation.targetType() == ElementType.FIELD
			val classAnnotations = classDeclarations[annotation.clazz()].orEmpty()
			val scope = classAnnotations.firstOrNull { it.annotationType() == transPrefix }?.annotationData()
			val declaredModId = (values["modId"] as String?).orEmpty()
				.ifEmpty { (scope?.get("modId") as String?).orEmpty() }
				.ifEmpty {
					if (!field) return@ifEmpty ""
					val classModIds = classAnnotations.mapNotNull { (it.annotationData()["modId"] as String?)?.takeIf(String::isNotEmpty) }.distinct()
					check(classModIds.size <= 1) { "${annotation.location()} must declare modId because its class declares different modIds: $classModIds" }
					classModIds.firstOrNull().orEmpty()
				}
			if (declaredModId.isEmpty()) {
				check(singleModFile) { "${annotation.location()} must declare modId because its file contains multiple mods" }
			} else if (declaredModId != modId) {
				continue
			}

			val explicitKey = values["key"] as String?
			val fieldNamePrefix = (values["namePrefix"] as String?).orEmpty()
			val fieldValuePrefix = (values["valuePrefix"] as String?).orEmpty()
			val useClassGroup = type == trans && field && explicitKey == null && fieldNamePrefix.isEmpty() && fieldValuePrefix.isEmpty()
			val classScope = scope.takeIf { useClassGroup }
			val namePrefix = fieldNamePrefix.ifEmpty { (classScope?.get("namePrefix") as String?).orEmpty() }
			val valuePrefix = fieldValuePrefix.ifEmpty { (classScope?.get("valuePrefix") as String?).orEmpty() }
			val group = if (useClassGroup && namePrefix.isEmpty() && valuePrefix.isEmpty()) {
				classAnnotations.firstOrNull { it.annotationType() == transVariants }?.annotationData()
			} else {
				null
			}
			val namespace = (values["namespace"] as String?).orEmpty()
				.ifEmpty { (classScope?.get("namespace") as String?).orEmpty() }
				.ifEmpty { (group?.get("namespace") as String?).orEmpty() }
				.ifEmpty { modId }
			val location = annotation.location()
			if (type == trans) {
				val key = explicitKey ?: run {
					check(field) { "@Trans $location must declare key" }
					val memberName = annotation.memberName()
					val groupPrefix = group?.get("keyPrefix") as String?
					when {
						namePrefix.isNotEmpty() -> prefixed(namePrefix, memberName)

						groupPrefix != null && group["useFieldValues"] != true -> prefixed(groupPrefix, memberName)

						else -> {
							val keys = fieldKeys.getOrPut(annotation.clazz()) {
								FieldTranslationKeys.read(modFile.file.findResource("${annotation.clazz().internalName}.class"))
							}
							val value = keys[memberName]
							check(!value.isNullOrEmpty()) {
								"@Trans $location requires a non-empty String constant or a field initialized by Component.translatable with a constant key"
							}
							val prefix = groupPrefix ?: valuePrefix
							if (prefix.isEmpty()) value else prefixed(prefix, value)
						}
					}
				}
				add(namespace, key, values, "@Trans $location")
			} else {
				val keyPrefix = values["keyPrefix"] as String
				for (variant in (values["value"] as List<*>?).orEmpty()) {
					variant as Map<*, *>
					val id = variant["id"] as String
					add(namespace, prefixed(keyPrefix, id), variant, "@TransVariants $location [$id]")
				}
			}
		}
	}

	private fun prefixed(prefix: String, suffix: String): String = if (prefix.endsWith('.')) "$prefix$suffix" else "$prefix.$suffix"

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
