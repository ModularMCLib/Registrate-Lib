package com.modularmc.registrate.providers.loot

import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.ValidationContextSource

/**
 * 需要额外校验的掉落表子提供器。NeoForge 完成注册表引导后，每种类型执行一次校验。
 * 仅在数据生成期间使用，校验时不再向引导上下文写入条目。
 */
interface RegistrateLootTables : LootTableSubProvider {
	/**
	 * 校验本轮生成的掉落表，并将发现的问题写入指定上下文。
	 *
	 * @param tables 共享的可重载注册表只读查询，包含原版及其他模组的条目
	 * @param validationContext 用于记录问题的校验上下文
	 */
	fun validate(tables: HolderLookup.RegistryLookup<LootTable>, validationContext: ValidationContextSource)
}
