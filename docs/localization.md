# 26.4 本地化与迁移

## 配置源语言

为每个生成语言数据的模组设置 `MinecraftLocale`。把原有 `.lang(String)` 和 `addRawLang` 文本实际使用的语言设为源语言。`defaultLang()` 从注册路径生成英文名称，适用于 `EN_US`。其他源语言的对象可用 `.lang(String)` 或 `.localization(...)` 声明源文本。

```java
import com.modularmc.registrate.Registrate;
import com.modularmc.registrate.localization.MinecraftLocale;
import java.nio.file.Path;

Registrate registrate = Registrate.create(MOD_ID).sourceLocale(MinecraftLocale.EN_US);
registrate.export().localization()
        .path(Path.of("build", "localization", "mymod.json"))
        .build();
```

`path` is the destination JSON file. Relative paths resolve against the DataGen process working directory. The export request is fulfilled after language callbacks have run once; the same declarations produce both Minecraft language files and the exchange document.

## 声明文本

物品、方块、实体和流体的 Builder 从注册对象取 Minecraft 原生翻译 Key。通用 Builder 可用 `.localization(keyFunction, text -> ...)` 指定取 Key 的方式。

```java
registrate.item("copper_ingot", Item::new)
        .localization(text -> text
                .source("Copper Ingot")
                .domain(Domain.MATERIALS)
                .type(TextType.MATERIAL)
                .translation(MinecraftLocale.ZH_CN, "铜锭"))
        .register();

var title = registrate.addLocalization(new TranslationKey(MOD_ID, "gui.mymod.voltage"),
        text -> text.source("Voltage: %s V").translation(MinecraftLocale.ZH_CN, "电压：%1$s V"));
```

`addLocalization` 返回可用于 GUI 的翻译组件。进度标题等跨侧文本可在模组构造期间声明，在服务端 DataGen 的进度回调中引用组件。`addLang`、`addRawLang` 和 `ProviderType.LANG` 回调都使用同一个源 Locale。

在 `registrate.terminology()` 中登记 `Domain`、`GlossaryTerm` 和 `MeasurementUnit`。用 `.localizationDefaults(defaults)` 设置模组级默认值，Builder 的 `.defaults(defaults)` 可设置条目级默认值。条目的显式参数覆盖对应默认值。

### 按语境选取术语

词表按声明所属的模组查询。完整源文本与词条匹配时，优先使用 `.glossaryIds("electric_potential")` 或 `.glossary(term)` 指定的术语。其余候选按 `Domain` 和 `TextType` 筛选，匹配程度相同的词条会报告声明位置与术语 ID。词表的首选译名可以补充缺少的译文。条目已有译文时，解析保留显式值，并提示禁用译名或词表未收录的写法。

通过 `registrate.terminology().register(glossary)` 接入项目自己的 `Glossary` 实现。接口通过 `find(id)` 查单条定义，通过 `findBySource(normalizedSource)` 返回完整标签的所有词义。源文本查询使用与 Locale 无关的小写形式。同一模组内的词条 ID 对应唯一的定义。

词条可登记缩写和别名、用 `TermRelation` 指定与其他词条的关系，以及关联已登记的单位 ID。单位通过 `MeasurementUnit.format(value, locale)` 格式化数值和符号。`UnitFormat` 配置 `DecimalFormat` 模式、小数分隔符和数值与符号之间的间距。

`DeclarationDefaults.Builder` 依次应用基础默认值、继承值和组合值，对应 `defaults`、`inherits` 和 `include`。同层的集合值可合并，冲突的文本类型或同 ID 词条会报错。声明可用 `.units("ohm")`、`.glossaryIds(...)` 等显式字段覆盖对应的默认值。

### 语言转换与回退

`registrate.deriveLocale(new LocaleDerivation(EN_US, EN_GB, converter))` 为模组注册转换规则。转换器处理未受保护的文本片段，可读取语言、Key 和声明。`LocaleDerivation.fallback(EN_GB, EN_AU)` 在缺少目标译文时使用已解析的输入语言。规则允许组成多步路径，循环会在 DataGen 收集时报告。已有译文优先于转换和回退。

DataGen 默认从已解析的 `zh_cn` 译文派生 `zh_tw`（台灣）和 `zh_hk`（香港）。转换先用 ICU 做简转繁，再应用 OpenCC 的地区字形规则。`zh_tw` 还应用台灣用词，例如将「软件」转换为「軟體」。

转换会保留 Minecraft 参数、样式标记、URL、换行和已声明的单位符号。默认的 `en_us → en_ud` 同样遵循这些规则，并用显式索引保持倒置后的参数含义。

### 导出交换数据

导出文档的 `formatVersion` 当前为 `1`。每个条目保留输出命名空间、原始 Key、源文本、SHA-256 源修订、领域、TextType、词条与单位引用、占位符签名和译文候选。译文记录包含 Locale、文本、来源类型与位置、源修订、审核状态和锁定标记。自动 Locale 变体也会进入记录，`source.location` 标明原始声明与转换路径。

JSON Schema 位于 [`localization-exchange.schema.json`](localization-exchange.schema.json)。条目按命名空间和 Key 排序，译文按 Locale、来源类型和来源位置排序。显式译文的 `status` 为 `null`；导入译文保留当前审核状态和其审核时使用的源修订。

### 导入人工译文

在模组初始化时用 `importTranslation` 登记已读入的译文。提供译者审核时对应的源文本修订，以及可以定位到文件或平台条目的来源。

```java
import com.modularmc.registrate.localization.ImportedTranslation;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.SourceRevision;
import com.modularmc.registrate.localization.TranslationKey;
import com.modularmc.registrate.localization.TranslationStatus;

registrate.importTranslation(new ImportedTranslation(
        new TranslationKey(MOD_ID, "item.mymod.copper_ingot"),
        MinecraftLocale.ZH_CN,
        "铜锭",
        SourceRevision.of("Copper Ingot"),
        TranslationStatus.APPROVED,
        false,
        "translations/zh_cn.json"));
```

DataGen 用模组当前选中的源文本核对修订。源文本变化会将译文标为 `STALE`。锁定译文仍可参与选择，未锁定的过期译文仅用于诊断，此时配置的术语、转换和回退规则可以继续解析目标 Locale。开发者显式声明优先，其次是锁定的导入译文和当前修订的普通导入译文。同一层级中，已批准、审核中和草稿依次参与选择。

## 注解声明

每种语言单独写一个注解。DataGen 根据 `sourceLocale` 选择源文，其余语言作为显式译文。每组必须提供源语言，语言注解的书写顺序不影响结果。原有 `.lang(...)`、`.localization(...)` 和 `addLocalization(...)` 调用保持不变。

| 用途 | 美式英语 | 简体中文 | 取键方式 |
| --- | --- | --- | --- |
| 普通文本 | `@EnUS` | `@ZhCN` | 完整键、字段名或字段值 |
| 枚举常量 | `@EnumEnUS` | `@EnumZhCN` | 前缀加小写常量名 |
| 可重复的变体 | `@VariantEnUS` | `@VariantZhCN` | 前缀加变体 `id` |

### 普通文本和公共设置

```java
@TransPrefix(modId = "mymod", valuePrefix = "gui.mymod")
final class Labels {
    @EnUS("Enable")
    @ZhCN("启用")
    static final String ENABLE = "enable";

    @TransPrefix(namePrefix = "power")
    @EnUS("Standby")
    @ZhCN("待机")
    static final String standby = "gui.mymod.power.standby";

    @TransKey("menu.mymod.title")
    @EnUS("Settings")
    @ZhCN("设置")
    static final String TITLE = "settings";
}
```

这三个字段依次生成 `gui.mymod.enable`、`gui.mymod.power.standby` 和 `menu.mymod.title`。

- 类和字段都可用 `@TransPrefix`。单模组文件可省略 `modId`，多模组文件必须指定。字段设置优先，`namespace` 默认取所属模组 ID。
- 类前缀、字段前缀和后缀依次拼接。字段有前缀时由字段决定后缀来源，否则沿用类设置。`namePrefix` 使用原始字段名，`valuePrefix` 使用字段值，同时提供时优先取名。两级都没有前缀时直接按值取键。
- 按值取键支持 Java 编译期字符串常量、Kotlin `const val` 和用常量键直接调用 `Component.translatable` 初始化的静态常量。
- 类上的普通文本必须用 `@TransKey` 指定完整键。动态构造的字段值也可用此方式。完整键跳过前缀，命名空间取同一位置的 `@TransPrefix.namespace` 或所属模组 ID。类上的完整键只用于类本身。

### 枚举常量

```kotlin
private const val MODE = "gui.mymod.mode"

@TransPrefix(namePrefix = MODE)
enum class Mode {
    @EnumEnUS("Low power")
    @EnumZhCN("低功率")
    LOW_POWER,
    ;

    val key = enumKey(MODE, name)
}
```

DataGen 和运行时的 `enumKey` 都生成 `gui.mymod.mode.low_power`。Java 可调用 `EnumText.enumKey(MODE, name())`。大小写转换使用 `Locale.ROOT`。DataGen 从字节码识别枚举常量，不初始化枚举类。枚举专用注解需要 `namePrefix`，标到普通字段上会报错。

### 同一位置的多个变体

```kotlin
@TransPrefix(valuePrefix = "gui.mymod.preview")
class Preview {
    @TransPrefix(valuePrefix = "material")
    @VariantEnUS("count", "Count")
    @VariantZhCN("count", "数量")
    @VariantEnUS("name", "Name")
    @VariantZhCN("name", "名称")
    private var material = 0
}
```

变体在同一个类或字段上按 `id` 配对。示例生成 `gui.mymod.preview.material.count` 和 `gui.mymod.preview.material.name`。没有前缀时 `id` 就是完整键。Java 写作 `@VariantEnUS(id = "count", value = "Count")`。Kotlin 属性需要有后备字段。

### 自定义语言注解

将 `@TranslationBinding` 标在注解定义上即可。内置注解与模组自定义注解使用同一套发现规则，无需注册回调、注解处理器或 KSP。

```kotlin
@TranslationBinding(MinecraftLocale.FR_FR)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
annotation class FrFR(val value: String)

@TranslationBinding(MinecraftLocale.FR_FR, TranslationTarget.ENUM)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.FIELD)
annotation class EnumFrFR(val value: String)

@TranslationBinding(MinecraftLocale.FR_FR, TranslationTarget.VARIANT)
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FIELD)
@Repeatable
annotation class VariantFrFR(val id: String, val value: String)
```

现在可以在 `@EnUS("Enable")` 旁写 `@FrFR("Activer")`。Java 定义使用 `@TranslationBinding(locale = MinecraftLocale.FR_FR)` 和 `String value()`。语言注解须保留在字节码中。文本用必填的字符串参数 `value`，变体还需要非空白的 `id`。DataGen 从 NeoForge 的模组扫描数据中索引注解定义，然后只收集所属模组文件中的文本。

### 从嵌套注解迁移

旧的 `@Trans`、`@Translation`、`@Variant`、`@TransVariants` 已移除。升级前需要迁移注解声明并重新编译。旧字节码里的声明不会被新扫描器收集。若项目仍依赖 RegistrateLib 的 `annotationProcessor` 或 `ksp`，请移除这些依赖，并清理旧的索引文件。

- 将源文和译文拆成各语言的注解，按模组的源语言选择对应注解。完整键移到 `@TransKey`，其余公共设置移到 `@TransPrefix`。
- 枚举常量改用 `@EnumEnUS`、`@EnumZhCN` 等。原本自行扫描枚举的模组可移除对应的 DataGen 监听器。
- 将变体展开成同位置、同 `id` 的各语言注解。字段前缀始终接在类前缀之后。若旧的 `keyPrefix` 表示完整路径，应将声明放在无公共前缀的位置或去掉已由类提供的部分。

同一位置同一语言的重复异值、缺少源文和占位符不匹配都会在 DataGen 中报错。`%s` 的隐式索引按出现顺序分配，译文可用 `%1$s` 等显式索引重排。

## 注册兼容性

- `RegistryEntry.metadata()` 提供条目的本地化声明和 DataGen 回调视图。读取本地化声明所引用的原生 Key 时，目标 Holder 需要已绑定。
- BlockItem 复用方块名称时，使用同一个翻译 Key。流体的 ID 和翻译键变更见下方迁移说明。
- 混合源码项目可在 Java 的 `@Mod` 入口创建 `Registrate` 并把它传给 Kotlin 注册类。测试模组用同一实例注册 `testmod:magic_item_model`，GameTest 从 Java 入口的实例查找该方块，并核对 BlockItem 的 `block.testmod.magic_item_model`。
- 同一个 Registrate 实例内，同一注册表的重复 ID 会在提交时失败。不同注册表可以使用相同的名称。

## 从 26.3 迁移到 26.4

使用 Java 25 和 Minecraft 26.4.1 重新编译下游模组。首次发布后，将依赖改为 `registratelib-26.4.1`，直接引用 MMCLUtils 时使用 `mmclutils-26.4.1`。语言注解、枚举翻译键和链式本地化调用保持不变。

- 流体只注册一次。原来引用 `modid:flowing_oil` 的标签和数据包改用 `modid:oil`，删除重复项。源状态使用 `entry.getSource()`，流动状态使用 `entry.get().getFlowing(level)`。将旧的 `fluid_type.modid.oil` 语言键迁移到 `fluid.modid.oil`，保留已有的 `block.*` 和 `item.*` 键。重新生成资源，升级旧存档前先用副本验证，库不自动重映射旧流体 ID。
- `fluid(name, still, flow)` 默认创建 `BaseFlowingFluid`。移除 `FluidType::new` 和独立的源流体工厂。将属性配置合并到 `.properties(...)`，亮度使用 `lightEmission(...)`。自定义工厂接收 `Fluid.Properties` 和可空的液体方块供应器。客户端扩展改用 `IClientFluidExtensions`。参见 [FluidBuilder](builders.md#fluidbuilder) 和 [FluidEntry](entries.md#fluidentry--流体条目--fluid-entry)。
- 原有的 `.renderer(() -> MyRenderer::new)` 写法不变。实体渲染器、方块实体渲染器和菜单界面分别进入同名的客户端注册表，移除自行重复登记的旧回调。显式引用界面工厂类型时改用 `MenuScreens.ScreenConstructor`。菜单附加数据仍通过 `MenuEntry.open` 写入，未传数据时工厂收到的缓冲区为 `null`。
- 通用提供器改用 `context.registries()` 查询全部数据包注册表。`ProviderType.create` 只接收一组查询。直接构造 `RegistrateDataProvider` 时传入所属实例、当前事件和 `event.addProvider` 提供的 `PackOutput`。通常由 Registrate 自动完成绑定。纹饰锻造配方使用模板物品键，战利品校验区分警告与错误。参见[数据提供者](providers.md)。

## 从 26.2 迁移到 26.3

把依赖切换到 `registratelib-26.3`，直接引用 MMCLUtils 的项目同步改用 `mmclutils-26.3`，使用 Java 25 重新编译。语言注解、枚举翻译键和链式本地化调用保持不变。

- 手动添加标签或设置创造模式标签页时，用 `entry.key()` 取得非空的注册键。
- 物品组件可直接使用 `cookingFuel(key)` 和 `compostable(key)`。继续使用 `burnTime(ticks)` 或自定义堆肥概率时，重新运行 DataGen 并打包生成的 `context_int_provider` 数据，移除旧版燃料和堆肥数据映射。农民村民的堆肥权限可[单独设置](advanced.md#物品组件与数据映射--item-components-and-data-maps)。
- `makeDatapackRegistry` 创建世界注册表，`makeReloadableRegistry` 创建服务端可重载注册表。将 `RegistrateDatapackProvider` 和 `getDatapackRegistryProviders()` 的调用迁至 `ProviderType.DYNAMIC` 回调，通过 `entries.add(...)` 登记条目或维度。`DataProviderInitializer.add` 接收 `SingleRegistryBootstrap`。
- `DYNAMIC`、`RECIPE`、`ADVANCEMENT` 和 `LOOT` 在 `GatherDataRegistryEntriesEvent` 收集，使用回调参数执行查询。移除对 `RECIPE_RUNNER` 的依赖。通用提供器的工厂参数由 `GeneratorData` 改为 `ProviderType.Context`，通过 `worldLookupProvider()` 和 `reloadableLookupProvider()` 分别取得两层查询。自行调用 `ProviderType.create` 时需传入两组查询。
- 配方仍可调用 `.save(prov)`，带条件的配方及解锁进度共用加载条件。独立进度使用 `.save(adv, id, conditions...)` 或 `holder.register(adv, conditions...)`。根进度改用 `rootDisplay`，背景标识省略 `textures/` 和 `.png`。详见[数据提供者](providers.md)。
- 自定义 `LootType.register` 工厂接收 `LootTableSubProvider.Context`、所属 `AbstractRegistrate` 和生成回调。通过 `lookup(Registries.ENCHANTMENT)` 等方法查找条目，整型数量用 `ContextIntProviders`，浮点倍率用 `ContextFloatProviders`。普通子提供器实现 `LootTableSubProvider.run()`。需要额外校验时实现 `RegistrateLootTables`，`validate` 收到包含原版和各模组条目的只读查询。

## 从 26.1 迁移到 26.2

语言注解、枚举翻译键和链式本地化调用保持不变。把依赖切换到 `registratelib-26.2`，使用 Java 25 重新编译。直接依赖 MMCLUtils 的项目也要改用 `mmclutils-26.2`。

- 构建器仍使用 `.tag(...)`。手动生成标签时，把 `provider.tag(tag).add(entry.get())` 改为 `provider.tag(tag).add(entry.getKey())`，并确保条目和标签属于同一个注册表。
- 需要调用 `tag(...)` 的回调可以让编译器推导类型。显式引用 `RegistrateTagsProvider.Key`、`Intrinsic` 或 `IntrinsicTags` 时，改用 `RegistrateTagsProvider.KeyTags<T>`。物品标签仍使用 `RegistrateItemTagsProvider`，可继续调用 `copy(...)`。
- 自定义标签提供者的 `registerIntrinsicTag` 和 `registerDynamicTag` 统一为 `ProviderType.registerTag(providerName, typeName, registryKey)`，不再传入注册表实例。详见[数据提供者](providers.md)。
- 进度条件的 `Criterion`、`EnterBlockTrigger` 和 `InventoryChangeTrigger` 移至 `net.minecraft.advancements.triggers`。`ItemPredicate` 和 `MinMaxBounds` 移至 `net.minecraft.advancements.predicates`。
- 自定义维度的 `infiniburn` 参数需要 `HolderSet<Block>`。示例通过 `context.lookup(Registries.BLOCK).getOrThrow(BlockTags.INFINIBURN_OVERWORLD)` 取得集合。原版方块实体类型常量改从 `BlockEntityTypes` 读取。

## 从 1.21.1 迁移到 26.1

- 资源 ID 使用 `Identifier`，通过 `ResourceKey.identifier()` 读取注册位置。物品与方块 Builder 会给构造属性设置注册 Key。
- 方块着色使用 `.color(() -> () -> List.of(BlockTintSources.constant(0xFFFF0000)))`，物品着色在模型回调中声明。流体纹理通过 `.model(still, flowing)` 或 `FluidModel.Unbaked` 声明。
- 迁移时移除 1.21.1 的 `BlockBuilder.addLayer` 和 `FluidBuilder.renderType` 调用。26.1 根据方块四边形和流体模型的材质透明度选择区块渲染层。
- `.spawnEgg(egg -> egg.model(...))` 使用 26.1 的刷怪蛋组件和物品模型。渲染器采用独立的 RenderState，实体创建通过 `EntityEntry.create(level, reason)` 指定 `EntitySpawnReason`。
- 配方继续通过 `ProviderType.RECIPE` 添加回调。烹饪配方显式接收 `CookingBookCategory`，标签原料使用 `DataIngredient.tag(HolderSet.Named<Item>)`。
