package com.modularmc.registrate.providers.core

import com.modularmc.registrate.AbstractRegistrate
import com.modularmc.registrate.localization.MinecraftLocale
import com.modularmc.registrate.localization.export.LocalizationExportOutput
import com.modularmc.registrate.localization.resolution.TranslationRegistry

import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.data.event.GatherDataEvent

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList

import java.nio.file.Path
import java.util.concurrent.CompletableFuture

/** 每个主包运行自己的资源任务。同一目录的最后一个任务负责合并所有模组的语言声明。 */
internal class DataGenBatch private constructor(private val output: PackOutput) : DataProvider {
	private val root = output.outputFolder.toAbsolutePath().normalize()
	private val participants = ObjectArrayList<RegistrateDataProvider>()
	private val languages = pending.getOrPut(root) { Languages() }

	init {
		languages.remaining++
	}

	override fun run(cache: CachedOutput): CompletableFuture<*> {
		val resources = CompletableFuture.allOf(*Array(participants.size) { participants[it].runResources(cache) })
		if (--languages.remaining > 0) return resources

		pending.remove(root)
		languages.providers.sortBy(RegistrateDataProvider::getName)
		return resources.thenCompose { writeLanguages(cache, output, languages.providers) }
	}

	override fun getName(): String = "Registrate data and languages"

	private class Languages {
		val providers = ObjectArrayList<RegistrateDataProvider>()
		var remaining = 0
	}

	companion object {
		// NeoForge 在生成线程上按模组收集主包，再按输出目录依次执行各包的提供器。
		private val pending = Object2ObjectOpenHashMap<Path, Languages>()

		fun attach(event: GatherDataEvent, owner: AbstractRegistrate<*>): RegistrateDataProvider {
			val batch = event.generator.providersView.values.firstNotNullOfOrNull { it as? DataGenBatch } ?: event.addProvider(::DataGenBatch)
			val provider = RegistrateDataProvider(owner, event, batch.output)
			batch.participants.add(provider)
			batch.languages.providers.add(provider)
			return provider
		}

		fun writeLanguages(cache: CachedOutput, output: PackOutput, participants: List<RegistrateDataProvider>): CompletableFuture<*> {
			val translations = TranslationRegistry()
			val exportRegistries = Object2ObjectLinkedOpenHashMap<String, TranslationRegistry>()
			val exportLocales = Object2ObjectOpenHashMap<String, MinecraftLocale>()
			val exportPaths = Object2ObjectOpenHashMap<String, Path>()
			val exportOwners = Object2ObjectOpenHashMap<Path, String>()
			for (provider in participants) {
				if (!provider.hasLanguageProvider()) continue
				val path = provider.localizationExportPath() ?: continue
				val modId = provider.modId
				val locale = provider.localizationSourceLocale()
				val previousLocale = exportLocales.putIfAbsent(modId, locale)
				check(previousLocale == null || previousLocale == locale) { "[$modId] Registrate instances use different source locales" }
				val previousPath = exportPaths.putIfAbsent(modId, path)
				check(previousPath == null || previousPath == path) { "[$modId] Registrate instances use different localization export paths" }
				val previousOwner = exportOwners.putIfAbsent(path, modId)
				check(previousOwner == null || previousOwner == modId) { "Localization exports for $previousOwner and $modId use the same path $path" }
				exportRegistries.computeIfAbsent(modId) { TranslationRegistry(translations) }
			}
			for (provider in participants) provider.collectTranslations(translations, exportRegistries[provider.modId])

			val writes = ObjectArrayList<CompletableFuture<*>>(exportRegistries.size + 1)
			writes.add(LanguageOutput.write(cache, output, translations))
			val iterator = exportRegistries.object2ObjectEntrySet().fastIterator()
			while (iterator.hasNext()) {
				val entry = iterator.next()
				val document = entry.value.export(entry.key, exportLocales.getValue(entry.key))
				writes.add(LocalizationExportOutput.write(cache, exportPaths.getValue(entry.key), document))
			}
			return CompletableFuture.allOf(*writes.toTypedArray())
		}
	}
}
