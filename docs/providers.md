# 数据提供者 / Data Providers

RegistrateLib 内置了自动数据生成系统。当你通过构建器注册对象时，它会自动收集数据生成任务，并在数据生成运行时统一输出。

RegistrateLib has a built-in automatic data generation system. When you register objects through builders, it automatically collects data generation tasks and outputs them uniformly during datagen runs.

---

## 提供者类型 / Provider Types

### 服务端提供者 / Server Providers

| 类型 / Type          | 类 / Class                                             | 描述 / Description                       |
|--------------------|-------------------------------------------------------|----------------------------------------|
| `DYNAMIC`          | `DatapackRegistryGatherer`                            | 世界、维度和可重载注册表 / World, dimension and reloadable registries |
| `DATA_MAP`         | `RegistrateDataMapProvider`                           | 数据映射 / Data maps                       |
| `RECIPE`          | `RegistrateRecipeProvider`                            | 配方 / Recipes                            |
| `ADVANCEMENT`      | `RegistrateAdvancementProvider`                       | 进度 / Advancements                      |
| `LOOT`             | `RegistrateLootTableProvider`                         | 战利品表 / Loot tables                     |
| `BLOCK_TAGS`       | `RegistrateTagsProvider.KeyTags<Block>`               | 方块标签 / Block tags                      |
| `ITEM_TAGS`        | `RegistrateItemTagsProvider`                          | 物品标签 / Item tags                       |
| `FLUID_TAGS`       | `RegistrateTagsProvider.KeyTags<Fluid>`               | 流体标签 / Fluid tags                      |
| `ENTITY_TAGS`      | `RegistrateTagsProvider.KeyTags<EntityType<?>>`       | 实体标签 / Entity type tags                |
| `ENCHANTMENT_TAGS` | `RegistrateTagsProvider.KeyTags<Enchantment>`          | 附魔标签 / Enchantment tags                |
| `GENERIC_SERVER`   | `RegistrateGenericProvider`                           | 通用服务端提供者 / Generic server provider     |

### 客户端提供者 / Client Providers

| 类型 / Type        | 类 / Class                   | 描述 / Description                   |
|------------------|-----------------------------|------------------------------------|
| `MODEL`          | `RegistrateModelProvider`   | 模型和方块状态 / Models & blockstates     |
| `LANG`           | `RegistrateLangProvider`    | 语言文件（en_us + en_ud）/ Lang files    |
| `GENERIC_CLIENT` | `RegistrateGenericProvider` | 通用客户端提供者 / Generic client provider |

---

## 子生成器类型 / Sub-generator Types

这些是更细粒度的生成器键，通常用于构建器的 `setData()` 方法。  
These are finer-grained generator keys, typically used in builder `.setData()`.

| 生成器 / Generator | 所属提供者 / Parent Provider | 用途 / Purpose                                   |
|-----------------|-------------------------|------------------------------------------------|
| `BLOCKSTATE`    | `MODEL`                 | 单个对象的方块状态生成 / Per-object blockstate generation |
| `ITEM_MODEL`    | `MODEL`                 | 单个对象的物品模型生成 / Per-object item model generation |

---

## 构建器中集成数据生成 / Data Generation in Builders

大多数构建器提供了直接的方法来配置数据生成：  
Most builders provide direct methods to configure data generation:

```java
REGISTRATE.block("my_block", MyBlock::new)
    .simpleItem()
    .blockstate(() -> (ctx, prov) -> prov.createTrivialCube(ctx.getEntry()))
    .lang("My Block")
    .defaultLoot()
    .register();
```

---

## RegistrateLangProvider —— 语言提供者 / Lang Provider

按模组的源 Locale 和显式译文生成语言文件。由 `en_us` 条目派生 `en_ud`（上下颠倒）文本。 [本地化与迁移](localization.md)

Generates language files from the mod's source locale and explicit translations. Derives upside-down text from `en_us` entries.

```java
// 通过 Registrate 添加语言条目 / Add lang entries via Registrate
REGISTRATE.addRawLang("key", "value");                    // 原始语言键 / raw lang key
REGISTRATE.addLang("tooltip", blockId, "My Tooltip");     // 工具提示 / tooltip
REGISTRATE.addLang("item", itemId, "suffix", "Name");     // 带后缀的物品名称 / item name with suffix

// 从构建器自动生成 / Auto-generated from builders
// 调用 .defaultLang() 或 .lang("name") 即可 / call .defaultLang() or .lang("name")
```

### 手动使用 / Manual Usage

```java
// 直接访问语言提供者 / Access the lang provider directly
REGISTRATE.addDataGenerator(ProviderType.LANG, provider -> {
    provider.addBlock(MY_BLOCK);
    provider.addItem(MY_ITEM);
    provider.addBlockWithTooltip(MY_BLOCK, "block.mymod.my_block", "A wonderful block");
});
```

---

## RegistrateTagsProvider —— 标签提供者 / Tag Provider

标签管理可以通过构建器链式调用或在数据生成器中手动完成。  
Tag management can be done via builder chaining or manually in data generators.

### 通过构建器 / Via Builders

```java
REGISTRATE.block("my_block", Block::new)
    .simpleItem()
    .tag(BlockTags.STAIRS, BlockTags.DRAGON_IMMUNE)
    .tag(BlockTags.WITHER_IMMUNE)
    .register();

REGISTRATE.item("my_item", Item::new)
    .tag(ItemTags.BEDS)
    .register();
```

### 手动使用 / Manual Usage

`TagAppender<T>` 接收 `ResourceKey<T>`。使用 `entry.key()` 取得非空注册键。内置和动态注册表都通过 `ProviderType.registerTag(providerName, typeName, registryKey)` 登记标签提供者。流体标签只需添加一次流体键，源状态和流动状态都能匹配。

`TagAppender<T>` takes a `ResourceKey<T>`. Use `entry.key()` for a non-null registry key. Register tag providers for both built-in and dynamic registries with `ProviderType.registerTag(providerName, typeName, registryKey)`. A single fluid key matches both source and flowing states.

```java
ItemEntry<Item> myItem = REGISTRATE.item("my_item", Item::new).register();
REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, provider -> {
    provider.tag(ItemTags.BEDS).add(myItem.key());
});
```

### 复制方块标签到物品标签 / Copy Block Tags to Item Tags

```java
// ItemTagsProvider 支持从方块标签复制到物品标签
// ItemTagsProvider supports copying block tags to item tags
REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, provider -> {
    var stairs = BlockItemTags.STAIRS;
    provider.copy(stairs.block(), stairs.item());
});
```

---

## RegistrateRecipeProvider —— 配方提供者 / Recipe Provider

在构建器中通过 `.recipe()` 添加配方：  
Add recipes in builders via `.recipe()`:

```java
REGISTRATE.block("my_block", MyBlock::new)
    .simpleItem()
    .recipe((ctx, prov) -> {
        prov.shaped(RecipeCategory.MISC, ctx.getEntry())
            .pattern("DDD").pattern("DED").pattern("DDD")
            .define('D', Items.DIAMOND)
            .define('E', Items.EGG)
            .unlockedBy("has_egg", prov.has(Items.EGG))
            .save(prov);

        prov.food(DataIngredient.items(ctx), RecipeCategory.MISC, CookingBookCategory.MISC, () -> Blocks.DIAMOND_BLOCK, 1f);
    })
    .register();
```

### 便捷方法 / Convenience Methods

| 方法 / Method                                                        | 描述 / Description                              |
|--------------------------------------------------------------------|-----------------------------------------------|
| `smelting(DataIngredient, RecipeCategory, CookingBookCategory, Supplier, float)` | 烧炼配方 / Smelting recipe |
| `blasting(...)`                                                    | 高炉配方 / Blasting recipe                        |
| `smoking(...)`                                                     | 烟熏配方 / Smoking recipe                         |
| `campfire(...)`                                                    | 营火配方 / Campfire recipe                        |
| `stonecutting(...)`                                                | 切石机配方 / Stonecutting recipe                   |
| `smeltingAndBlasting(...)`                                         | 同时生成烧炼和高炉配方 / Both smelting & blasting        |
| `food(...)`                                                        | 食物配方（烧炼）/ Food cooking recipe                 |
| `storage(...)`                                                     | 存储压缩配方（3x3 或 2x2）/ Storage compression recipe |
| `singleItem(...)`                                                  | 单物品配方 / Single item recipe                    |
| `planks(...)`                                                      | 木板配方 / Planks recipe                          |
| `stairs(...)`                                                      | 楼梯配方 / Stairs recipe                          |
| `slab(...)`                                                        | 台阶配方 / Slab recipe                            |
| `fence(...)`                                                       | 栅栏配方 / Fence recipe                           |
| `fenceGate(...)`                                                   | 栅栏门配方 / Fence gate recipe                     |
| `wall(...)`                                                        | 墙配方 / Wall recipe                             |
| `door(...)`                                                        | 门配方 / Door recipe                             |
| `trapDoor(...)`                                                    | 活板门配方 / Trapdoor recipe                       |
| `hangingSignBuilder(result, ingredient)`                             | 创建原生悬挂式告示牌配方构建器 / Create the native hanging sign recipe builder |
| `carpetBuilder(category, result, base)`                               | 用 `Ingredient` 构建地毯配方 / Build a carpet recipe from an `Ingredient` |
| `cushionRecipe(woolSlab, result)`                                      | 用羊毛台阶生成坐垫配方 / Save a cushion recipe using a wool slab |

配方和对应的解锁进度在同一轮注册。若配方仅在指定模组加载时生效，可将条件传入 `prov.withConditions(...)`，解锁进度会继承该条件。生成纹饰锻造配方时，`trimSmithing` 的第一个参数是模板物品的 `ResourceKey<Item>`。

Recipes and their unlock advancements register together. Keep using `.save(prov)` for unconditional recipes. For a mod-dependent recipe, pass the condition to `prov.withConditions(...)` so it also applies to the unlock advancement. For armor trims, pass the template's `ResourceKey<Item>` as the first argument to `trimSmithing`.

```java
REGISTRATE.addDataGenerator(ProviderType.RECIPE, prov ->
    prov.carpetBuilder(RecipeCategory.DECORATIONS, Items.CARPET.white(), Ingredient.of(Items.WOOL.white()))
        .unlockedBy("has_wool", prov.has(Items.WOOL.white()))
        .save(prov.withConditions(new ModLoadedCondition("othermod")), MOD_ID + ":white_carpet"));
```

### 悬挂式告示牌 / Hanging Signs

从 `hangingSign(result, log)` 迁移时，在配方回调中使用 `hangingSignBuilder`，传入 `Ingredient` 并显式解锁和保存。下例保留了原来的解锁条件、默认配方 ID 和每次 6 个的产量。

To migrate from `hangingSign(result, log)`, call `hangingSignBuilder` with an `Ingredient` in the recipe callback, then set the unlock criterion and save the recipe. This preserves the original unlock condition, default recipe ID and yield of six.

```java
recipes.hangingSignBuilder(result, Ingredient.of(log))
        .unlockedBy("has_stripped_logs", recipes.has(log))
        .save(recipes);
```

---

## RegistrateLootTableProvider —— 战利品表提供者 / Loot Table Provider

### 通过构建器 / Via Builders

```java
REGISTRATE.block("my_block", MyBlock::new)
    .loot((prov, block) -> {
        prov.dropOther(block, Items.DIAMOND);
    })
    .register();

REGISTRATE.entity("my_entity", MyEntity::new, MobCategory.CREATURE)
    .loot((prov, type) -> {
        prov.add(type, LootTable.lootTable()
            .withPool(LootPool.lootPool()
                .add(LootItem.lootTableItem(Items.DIAMOND)
                    .apply(SetItemCountFunction.setCount(
                        ContextIntProviders.between(1, 3))))));
    })
    .register();
```

### 可用方法 / Available Methods

从 `RegistrateBlockLootTables`（继承自 `BlockLootSubProvider`）：  
From `RegistrateBlockLootTables` (extends `BlockLootSubProvider`):

| 方法 / Method                           | 描述 / Description                       |
|---------------------------------------|----------------------------------------|
| `dropSelf(Block)`                     | 掉落自身 / Drop itself                     |
| `dropOther(Block, ItemLike)`          | 掉落其他物品 / Drop other item               |
| `createSingleItemTable(ItemLike)`     | 单物品掉落表 / Single item drop table        |
| `createSilkTouchDispatchTable(Block, LootPoolEntryContainer.Builder<?>)` | 精准采集掉落表 / Silk touch drop table |
| `createSlabItemTable(Block)`          | 台阶掉落表（保证掉落 2 个）/ Slab drop table       |
| `createDoorTable(Block)`              | 门掉落表 / Door drop table                 |
| `createOreDrop(Block, ItemLike)`      | 矿石掉落 + 精准采集 / Ore drop with silk touch |

### 自定义战利品表 / Custom Loot Tables

`addLootAction` 的回调接收原版 `LootTableSubProvider.Context`。使用 `output.lookup(...)` 查询注册表，使用 `output.accept(...)` 提交战利品表。

The `addLootAction` callback receives a vanilla `LootTableSubProvider.Context`. Use `output.lookup(...)` to access registries and `output.accept(...)` to submit a loot table.

```java
var chest = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(MOD_ID, "chests/supply"));
REGISTRATE.addDataGenerator(ProviderType.LOOT, loot ->
    loot.addLootAction(LootContextParamSets.CHEST, output ->
        output.accept(chest, LootTable.lootTable().withPool(
            LootPool.lootPool().add(LootItem.lootTableItem(Items.APPLE))))));
```

原版在写出前校验战利品上下文。`RegistrateLootTables.validate` 在共享注册表就绪后检查跨模组规则。通过 `reporter().reportWarning(...)` 记录警告，使用 `reporter().reportError(...)` 使 DataGen 失败。附加校验报告错误时，目录中可能已有文件。只打包成功生成的输出。

Vanilla validates loot contexts before writing files. Use `RegistrateLootTables.validate` for additional checks across mods once the shared registries are available. Call `reporter().reportWarning(...)` to log a warning or `reporter().reportError(...)` to fail DataGen. Files may already exist at this stage. Package the output only after a successful run.

---

## RegistrateAdvancementProvider —— 进度提供者 / Advancement Provider

```java
var root = Identifier.fromNamespaceAndPath(MOD_ID, "root");
var title = REGISTRATE.addLang("advancements", root, "title", "Test Advancement");
var description = REGISTRATE.addLang("advancements", root, "description", "Get an egg.");
REGISTRATE.addDataGenerator(ProviderType.ADVANCEMENT, adv -> {
    Advancement.Builder.advancement()
        .addCriterion("has_egg",
            InventoryChangeTrigger.TriggerInstance.hasItems(Items.EGG))
        .rootDisplay(Items.EGG,
            title, description,
            Identifier.withDefaultNamespace(
                "gui/advancements/backgrounds/stone"),
            AdvancementType.TASK, true, true, false)
        .save(adv, root.toString());
});
```

需要加载条件时，使用 `.save(adv, id, condition)` 或 `holder.register(adv, condition)`。两种写法都会在进度 JSON 中生成 `neoforge:conditions`。

For conditional advancements use `.save(adv, id, condition)` or `holder.register(adv, condition)`. Both forms write `neoforge:conditions` to the advancement JSON.

---

## 数据包注册表 / Datapack Registries

`DYNAMIC` 将 `GatherDataRegistryEntriesEvent` 的收集器传给回调。对每个注册表调用 `entries.add`，NeoForge 会选择对应的注册表层，并将条目加入共享查询。配方、进度和战利品使用同一套引导流程。引导回调可能分别为全局查询和模组输出执行，请在回调内创建构建器。

`DYNAMIC` passes the gatherer from `GatherDataRegistryEntriesEvent` to your callback. Call `entries.add` for each registry. NeoForge selects the layer and makes the entries available to other providers. Recipes, advancements and loot tables share this bootstrap process. Create builders inside the bootstrap callback because NeoForge can run it for both global lookups and mod output.

```java
var messages = REGISTRATE.makeDatapackRegistry("messages", Codec.STRING);
var hello = ResourceKey.create(messages, Identifier.fromNamespaceAndPath(MOD_ID, "hello"));
REGISTRATE.addDataGenerator(ProviderType.DYNAMIC, entries ->
    entries.add(messages, context -> context.register(hello, "Hello")));
```

维度类型与维度也可以在同一回调中依次登记。完整代码见 [TestMod.java](../test/src/main/java/com/modularmc/registratetest/mod/TestMod.java)。普通文件生成任务仍通过 `GENERIC_SERVER` 和 `GENERIC_CLIENT` 添加。

Register a dimension type and its dimension in the same callback, as shown in [TestMod.java](../test/src/main/java/com/modularmc/registratetest/mod/TestMod.java). Use `GENERIC_SERVER` and `GENERIC_CLIENT` for other file generators.

通用提供者通过 `ProviderType.Context.output()` 取得带模组 ID 的 `PackOutput`。使用 `context.registries()` 返回的 `CompletableFuture<HolderLookup.Provider>` 查询维度、世界、配方、进度和战利品表。已声明的前置提供者会把填充后的查询传给依赖它的提供者。

Generic providers receive a `ProviderType.Context`. Its `output()` gives the current mod's `PackOutput`. Use the `CompletableFuture<HolderLookup.Provider>` from `context.registries()` for dimensions, world data, recipes, advancements and loot tables. A declared prerequisite supplies its populated lookup to the dependent provider.

---

## 注册自定义提供者 / Registering Custom Providers

你可以通过 `ProviderType.registerServerData()` 和 `ProviderType.registerClientProvider()` 注册自己的提供者类型。

You can register your own provider types via `ProviderType.registerServerData()` and `ProviderType.registerClientProvider()`.

```java
// 注册自定义服务端数据提供者
// Register a custom server data provider
public static final ProviderType<MyCustomProvider> MY_PROVIDER =
    ProviderType.registerServerData("my_provider", MyCustomProvider::new);
```
