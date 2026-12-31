package com.modularmc.registrate.localization.annotation

import com.modularmc.registrate.AbstractRegistrate
import com.modularmc.registrate.localization.LocalizationDeclaration
import com.modularmc.registrate.localization.MinecraftLocale
import com.modularmc.registrate.localization.TranslationSource
import com.modularmc.registrate.localization.TranslationSource.Kind.DECLARED
import com.modularmc.registrate.localization.resolution.TranslationRegistry

import net.neoforged.fml.ModList
import net.neoforged.fml.loading.modscan.ModAnnotation.EnumHolder

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import org.objectweb.asm.Type

/** DataGen 首次收集时索引语言注解的定义，每个模组只收集自己文件里的文本。 */
internal object AnnotatedTranslations {
	private data class Binding(val locale: MinecraftLocale, val target: TranslationTarget)

	private val bindings = Object2ObjectOpenHashMap<Type, Binding>().apply {
		val marker = Type.getType(TranslationBinding::class.java)
		for (scan in ModList.get().allScanData) {
			for (annotation in scan.annotations) {
				if (annotation.annotationType() != marker) continue
				val values = annotation.annotationData()
				val locale = MinecraftLocale.valueOf((values.getValue("locale") as EnumHolder).value())
				val target = (values["target"] as EnumHolder?)?.let { TranslationTarget.valueOf(it.value()) } ?: TranslationTarget.TEXT
				val binding = Binding(locale, target)
				val previous = putIfAbsent(annotation.clazz(), binding)
				require(previous == null || previous == binding) { "Conflicting language bindings on ${annotation.clazz().className}" }
			}
		}
	}

	fun collect(owner: AbstractRegistrate<*>, locale: MinecraftLocale, registry: TranslationRegistry) {
		val file = ModList.get().getModFileById(owner.modid)
		val keys = AnnotationKeys(owner.modid, file)
		val declarations = Object2ObjectLinkedOpenHashMap<Declaration, Object2ObjectOpenHashMap<MinecraftLocale, String>>()
		// NeoForge 已将重复注解的子项逐个列出，只匹配登记的注解类型，跳过编译器生成的容器。
		for (annotation in file.file.scanResult.annotations) {
			val binding = bindings[annotation.annotationType()] ?: continue
			val site = AnnotationSite.of(annotation)
			if (!keys.belongsToMod(site)) continue
			val values = annotation.annotationData()
			val id = if (binding.target == TranslationTarget.VARIANT) {
				val id = values["id"] as? String
				require(!id.isNullOrBlank()) { "$site requires a non-blank variant id" }
				id
			} else {
				null
			}
			val declaration = Declaration(site, binding.target, id)
			val value = values["value"] as? String
			requireNotNull(value) { "${annotation.annotationType().className} at $declaration requires a String value" }
			val texts = declarations.getOrPut(declaration) { Object2ObjectOpenHashMap(2) }
			val previous = texts.putIfAbsent(binding.locale, value)
			require(previous == null || previous == value) { "Conflicting ${binding.locale.code()} texts at $declaration" }
		}

		val defaults = owner.localizationDefaultValues()
		val terminology = owner.terminology()
		for ((declaration, texts) in declarations) {
			val key = keys.resolve(declaration.site, declaration.target, declaration.id)
			val source = requireNotNull(texts.remove(locale)) { "Missing ${locale.code()} source for ${key.value} at $declaration" }
			val text = LocalizationDeclaration(source, texts, defaults.domains, defaults.type, defaults.glossary, defaults.glossaryIds, defaults.unitIds)
			registry.add(key, locale, text, TranslationSource(DECLARED, declaration.toString()), terminology)
		}
	}

	private data class Declaration(val site: AnnotationSite, val target: TranslationTarget, val id: String?) {
		override fun toString(): String = if (id == null) "$target $site" else "$target $site [$id]"
	}
}
