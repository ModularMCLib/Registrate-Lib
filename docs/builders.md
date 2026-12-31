# 构建器 API / Builder API

RegistrateLib 使用**流式构建器模式**（Fluent Builder Pattern）来声明和管理对象注册。每个构建器都提供链式方法调用来配置对象的不同方面，最后通过 `register()` 完成注册。

RegistrateLib uses the **Fluent Builder Pattern** to declare and manage object registration. Each builder provides chainable methods to configure different aspects of the object, finalised with `register()`.

---

## 目录 / Table of Contents

1. [AbstractBuilder —— 所有构建器的基类](#abstractbuilder)
2. [BlockBuilder —— 方块构建器](#blockbuilder)
3. [ItemBuilder —— 物品构建器](#itembuilder)
4. [BlockEntityBuilder —— 方块实体构建器](#blockentitybuilder)
5. [EntityBuilder —— 实体构建器](#entitybuilder)
6. [FluidBuilder —— 流体构建器](#fluidbuilder)
7. [MenuBuilder —— 菜单构建器](#menubuilder)

---

## AbstractBuilder

所有构建器的抽象基类，提供通用的构建器方法。  
Abstract base class for all builders, providing common builder methods.

```java
public abstract class AbstractBuilder<R, T extends R, P, S extends AbstractBuilder<R, T, P, S>>
```

### 通用方法 / Common Methods

| 方法 / Method                                | 描述 / Description                                                                              |
|--------------------------------------------|-----------------------------------------------------------------------------------------------|
| `register()`                               | 完成注册，返回对应的 `RegistryEntry` / Finalise registration, returns the corresponding `RegistryEntry` |
| `tag(ProviderType, TagKey...)`             | 为对象添加标签（通用版）/ Add tags to the object (generic)                                                |
| `removeTag(ProviderType, TagKey...)`       | 移除对象的标签 / Remove tags from the object                                                         |
| `lang(NonNullFunction<T, String>, String)` | 设置自定义语言键 / Set a custom lang key                                                              |
| `asOptional()`                             | 将此构建器标记为可选的 / Mark this builder as optional                                                   |
| `getResourceKey()`                         | 获取此构建器创建的资源的 `ResourceKey` / Get the `ResourceKey` for the resource                           |

### Builder 接口方法 / Builder Interface Methods

以下方法在 `Builder<R, T, P, S>` 接口中定义，对所有构建器可用：  
These methods are defined in the `Builder<R, T, P, S>` interface and available on all builders:

| 方法 / Method                                     | 描述 / Description                                                       |
|-------------------------------------------------|------------------------------------------------------------------------|
| `setData(GeneratorType, NonNullBiConsumer)`     | 为此对象设置数据生成器 / Set a data generator for this object                     |
| `removeData(GeneratorType)`                     | 移除数据生成器 / Remove a data generator                                      |
| `addMiscData(GeneratorType, NonNullConsumer)`   | 添加全局数据生成器 / Add a global data generator                                |
| `dataMap(DataMapType, ...)`                     | 为此对象添加数据映射 / Add a data map value                                      |
| `onRegister(NonNullConsumer)`                   | 注册完成时的回调 / Callback when registration completes                        |
| `onRegisterAfter(ResourceKey, NonNullConsumer)` | 在指定注册表注册完成后的回调 / Callback after another registry finishes registration |
| `transform(NonNullFunction)`                    | 对构建器应用变换函数 / Apply a transform function to the builder                 |
| `build()`                                       | 返回父构建器（用于嵌套构建器链）/ Return to parent builder                             |

---

## BlockBuilder

用于注册方块。  
Used for registering blocks.

```java
public class BlockBuilder<T extends Block, P>
        extends AbstractBuilder<Block, T, P, BlockBuilder<T, P>>
```

### 创建 / Creation

```java
// 由 Registrate 的 block() 方法创建 / Created via Registrate's block() method
registrate.block("my_block", MyBlock::new)
```

### 方法 / Methods

| 方法 / Method                                                          | 描述 / Description                                                                                         |
|----------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------|
| `properties(NonNullUnaryOperator<BlockBehaviour.Properties>)`        | 修改方块属性 / Modify block properties                                                                         |
| `initialProperties(NonNullSupplier<? extends Block>)`                | 从现有方块复制初始属性 / Copy initial properties from an existing block                                             |
| `simpleItem()`                                                       | 自动创建一个默认的 BlockItem / Automatically create a default BlockItem                                           |
| `item()`                                                             | 返回 `ItemBuilder<BlockItem, BlockBuilder<T,P>>`，用于自定义 BlockItem / Return ItemBuilder for custom BlockItem |
| `item(NonNullBiFunction)`                                            | 使用自定义工厂创建 BlockItem / Create BlockItem with a custom factory                                             |
| `simpleBlockEntity(BlockEntityFactory)`                              | 快速创建没有额外配置的方块实体 / Quickly create a block entity without extra configuration                              |
| `blockEntity(BlockEntityFactory)`                                    | 返回 `BlockEntityBuilder` 用于完全配置方块实体 / Return BlockEntityBuilder for full BE configuration                 |
| `color(NonNullSupplier<Supplier<List<BlockTintSource>>>)`           | 按索引注册方块着色源 / Register indexed block tint sources                                                        |
| `defaultBlockstate()`                                                | 使用默认方块状态生成 / Use default blockstate generation                                                           |
| `blockstate(NonNullSupplier<NonNullBiConsumer>)`                     | 自定义方块状态生成 / Custom blockstate generation                                                                 |
| `defaultLang()`                                                      | 自动生成语言条目 / Auto-generate lang entry                                                                      |
| `lang(String)`                                                       | 自定义语言名称 / Custom lang name                                                                               |
| `defaultLoot()`                                                      | 使用默认战利品表生成 / Use default loot table generation                                                           |
| `loot(NonNullBiConsumer)`                                            | 自定义战利品表生成 / Custom loot table generation                                                                 |
| `recipe(NonNullBiConsumer)`                                          | 添加配方生成 / Add recipe generation                                                                           |
| `clientExtension(NonNullSupplier<Supplier<IClientBlockExtensions>>)` | 添加客户端扩展 / Add client block extensions                                                                    |
| `tag(TagKey<Block>...)`                                              | 添加方块标签 / Add block tags                                                                                  |
| `register()`                                                         | 返回 `BlockEntry<T>` / Returns `BlockEntry<T>`                                                             |

### 示例 / Example

```java
public static final BlockEntry<MyStairsBlock> MY_STAIRS = REGISTRATE
        .block("my_stairs", MyStairsBlock::new)
        .simpleItem()  // 或 .item() 进行自定义 / or .item() for custom
        .tag(BlockTags.STAIRS)
        .blockstate(() -> (ctx, prov) -> prov.generateStairsBlock(ctx.getEntry(), prov.modBlockTexture(ctx.getName())))
        .lang("Special Stairs")
        .register();
```

---

## ItemBuilder

用于注册物品。  
Used for registering items.

```java
public class ItemBuilder<T extends Item, P>
        extends AbstractBuilder<Item, T, P, ItemBuilder<T, P>>
```

### 方法 / Methods

| 方法 / Method                                                         | 描述 / Description                           |
|---------------------------------------------------------------------|--------------------------------------------|
| `properties(NonNullUnaryOperator<Item.Properties>)`                 | 修改物品属性 / Modify item properties            |
| `initialProperties(NonNullSupplier<Item.Properties>)`               | 使用初始属性 / Use initial properties            |
| `tab(ResourceKey<CreativeModeTab>, ...)`                            | 添加到创造模式标签页 / Add to creative mode tab      |
| `removeTab(ResourceKey<CreativeModeTab>)`                           | 从标签页移除 / Remove from tab                   |
| `defaultModel()`                                                    | 使用默认物品模型 / Use default item model          |
| `defaultModel(ItemTintSource...)`                                 | 为默认模型指定着色源 / Generate a default model with tints |
| `model(NonNullSupplier<NonNullBiConsumer>)`                         | 自定义物品模型 / Custom item model                |
| `defaultLang()`                                                     | 自动生成语言条目 / Auto-generate lang entry        |
| `lang(String)`                                                      | 自定义语言名称 / Custom lang name                 |
| `recipe(NonNullBiConsumer)`                                         | 添加配方生成 / Add recipe                        |
| `cookingFuel(ResourceKey<ContextIntProvider>)`                        | 引用燃烧时间提供器 / Reference a burn time provider |
| `compostable(ResourceKey<ContextIntProvider>)`                        | 引用堆肥层数提供器 / Reference a compost layer provider |
| `burnTime(int)`                                                     | 设置熔炉燃烧时间（正整数，单位为游戏刻）/ Set a positive furnace burn time in ticks |
| `compostable(float)`                                                | 设置堆肥桶增加一层的概率 / Set the chance of adding a compost layer (`0.0–1.0`) |
| `clientExtension(NonNullSupplier<Supplier<IClientItemExtensions>>)` | 添加客户端扩展 / Add client item extensions       |
| `tag(TagKey<Item>...)`                                              | 添加物品标签 / Add item tags                     |
| `register()`                                                        | 返回 `ItemEntry<T>` / Returns `ItemEntry<T>` |

已有数值提供器时直接传入它的注册键。下面的物品复用原版的煤炭燃烧时间和 50% 堆肥概率，无需为这两个组件生成额外文件。

Pass registry keys to reuse existing providers. This item uses the burn time of coal and a 50% composting chance without generating extra files for either component.

```java
REGISTRATE.item("plant_charcoal", Item::new)
    .cookingFuel(ContextIntProviders.COOKING_TIME_COAL)
    .compostable(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM)
    .register();
```

`burnTime` 和自定义堆肥概率需要运行 DataGen，并将生成的 `data/<modid>/context_int_provider/` 目录打入模组。烟熏炉和高炉默认消耗一半的燃烧时间，向下取整。堆肥概率为 `0` 时不会增加层数，正概率时空桶的第一层必定成功。`0.3`、`0.5`、`0.65`、`0.85` 和 `1` 复用原版预设。重复配置同一个组件时，最后一次调用生效。

Run DataGen for `burnTime` and custom composting chances. Include `data/<modid>/context_int_provider/` in your mod. Smokers and blast furnaces halve the burn time by default, rounding down. A chance of `0` adds no layers. A positive chance always adds the first layer to an empty composter. Chances of `0.3`, `0.5`, `0.65`, `0.85` and `1` use vanilla presets. The last call for each component wins.

### 示例 / Example

```java
import net.neoforged.neoforge.common.Tags;

public static final ItemEntry<Item> MY_ITEM = REGISTRATE
        .item("my_item", Item::new)
        .properties(p -> p.food(new FoodProperties.Builder()
                .nutrition(4).saturationModifier(0.5f).build()))
        .tag(Tags.Items.FOODS)
        .tab(MyMod.CREATIVE_TAB)
        .register();
```

---

## BlockEntityBuilder

用于注册方块实体。  
Used for registering block entities.

```java
public class BlockEntityBuilder<T extends BlockEntity, P>
        extends AbstractBuilder<BlockEntityType<?>, BlockEntityType<T>, P, BlockEntityBuilder<T, P>>
```

### 方法 / Methods

| 方法 / Method                                               | 描述 / Description                                         |
|-----------------------------------------------------------|----------------------------------------------------------|
| `validBlock(NonNullSupplier<? extends Block>)`            | 为此方块实体关联一个有效方块 / Associate a valid block with this BE    |
| `validBlocks(NonNullSupplier<? extends Block>...)`        | 关联多个有效方块 / Associate multiple valid blocks               |
| `renderer(NonNullSupplier<NonNullFunction>)`              | 设置方块实体渲染器 / Set block entity renderer                    |
| `registerCapability(Consumer<RegisterCapabilitiesEvent>)` | 注册能力（Capability）/ Register capabilities                  |
| `register()`                                              | 返回 `BlockEntityEntry<T>` / Returns `BlockEntityEntry<T>` |

### 示例 / Example

```java
public static final BlockEntityEntry<MyBlockEntity> MY_BE = REGISTRATE
        .blockEntity("my_be", MyBlockEntity::new)
        .validBlock(() -> MyMod.MY_BLOCK)
        .renderer(() -> MyBERenderer::new)
        .register();
```

---

## EntityBuilder

用于注册实体。  
Used for registering entities.

```java
public class EntityBuilder<T extends Entity, P>
        extends AbstractBuilder<EntityType<?>, EntityType<T>, P, EntityBuilder<T, P>>
```

### 方法 / Methods

| 方法 / Method                                                                      | 描述 / Description                               |
|----------------------------------------------------------------------------------|------------------------------------------------|
| `properties(NonNullConsumer<EntityType.Builder<T>>)`                             | 修改实体类型属性 / Modify entity type properties       |
| `renderer(NonNullSupplier<NonNullFunction>)`                                     | 设置实体渲染器 / Set entity renderer                  |
| `attributes(Supplier<AttributeSupplier.Builder>)`                                | 设置实体属性 / Set entity attributes                 |
| `spawnPlacement(SpawnPlacementType, Heightmap.Types, SpawnPredicate, Operation)` | 设置生成放置规则 / Set spawn placement rules           |
| `spawnEgg()`                                                                     | 自动生成刷怪蛋 / Auto-generate spawn egg              |
| `spawnEgg(NonNullConsumer<ItemBuilder>)`                                         | 自定义刷怪蛋 / Custom spawn egg                      |
| `defaultLang()`                                                                  | 自动生成语言条目 / Auto-generate lang entry            |
| `lang(String)`                                                                   | 自定义语言名称 / Custom lang name                     |
| `loot(NonNullBiConsumer)`                                                        | 自定义战利品表 / Custom loot table                    |
| `tag(TagKey<EntityType<?>>...)`                                                  | 添加实体标签 / Add entity type tags                  |
| `register()`                                                                     | 返回 `EntityEntry<T>` / Returns `EntityEntry<T>` |

### 示例 / Example

```java
public static final EntityEntry<MyEntity> MY_ENTITY = REGISTRATE
        .entity("my_entity", MyEntity::new, MobCategory.CREATURE)
        .attributes(MyEntity::createAttributes)
        .renderer(() -> MyEntityRenderer::new)
        .spawnEgg()
        .spawnPlacement(SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.OR)
        .loot((prov, type) -> prov.add(type, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(Items.DIAMOND)))))
        .register();
```

---

## FluidBuilder

26.4 的每种流体只在 `Registries.FLUID` 中注册一次。源状态和流动状态共用同一 ID、标签和翻译键。

In 26.4, each fluid has one entry in `Registries.FLUID`. Its source and flowing states share an ID, tags and translation key.

```java
public class FluidBuilder<T extends FlowingFluid, P>
        extends AbstractBuilder<Fluid, T, P, FluidBuilder<T, P>>
```

### 创建 / Creation

`REGISTRATE.fluid("my_fluid")` 默认创建 `BaseFlowingFluid`、同名液体方块和 `my_fluid_bucket`。默认纹理位于模组命名空间中的 `block/my_fluid_still` 和 `block/my_fluid_flow`。

`REGISTRATE.fluid("my_fluid")` creates a `BaseFlowingFluid`, a liquid block with the same name and a `my_fluid_bucket`. Its default textures are `block/my_fluid_still` and `block/my_fluid_flow` in the mod namespace.

```java
public static final FluidEntry<BaseFlowingFluid> MY_FLUID = REGISTRATE
        .fluid("my_fluid",
                Identifier.withDefaultNamespace("block/water_still"),
                Identifier.withDefaultNamespace("block/water_flow"))
        .properties(p -> p.lightEmission(15))
        .register();
```

自定义流体可将 `MyFluid::new` 作为最后一个参数。工厂接收 `Fluid.Properties` 和可空的 `Supplier<? extends LiquidBlock>`。方块在流体之后注册，请将供应器传给父构造器，构造时不要取值。使用 `.noBlock()` 时供应器为 `null`。

Pass `MyFluid::new` as the last argument for a custom fluid. The factory receives `Fluid.Properties` and a nullable `Supplier<? extends LiquidBlock>`. Pass the supplier to the superclass without resolving it during construction. Blocks register after fluids. With `.noBlock()` the supplier is `null`.

### 方法 / Methods

| 方法 / Method | 描述 / Description |
| --- | --- |
| `properties(NonNullConsumer<Fluid.Properties>)` | 按调用顺序配置流体属性 / Configure fluid properties in call order |
| `defaultLang()`, `lang(String)`, `localization(...)` | 配置流体名称和译文 / Configure the fluid name and translations |
| `block()`, `block(factory)` | 返回液体方块构建器 / Configure the liquid block |
| `noBlock()` | 禁用方块 / Skip the block |
| `bucket()`, `bucket(factory)` | 返回桶物品构建器 / Configure the bucket item |
| `noBucket()` | 禁用桶，保留方块配置 / Skip the bucket and preserve block settings |
| `model(still, flow)`, `model(factory)` | 设置纹理或提供流体模型 / Set textures or supply the fluid model |
| `clientExtension(factory)` | 绑定 `IClientFluidExtensions` / Bind client extensions |
| `tag(tags...)`, `removeTag(tags...)` | 添加或移除标签 / Add or remove tags |
| `register()` | 返回 `FluidEntry<T>` / Return the fluid entry |

### 示例 / Example

```java
public static final FluidEntry<BaseFlowingFluid> GLOWING_WATER = REGISTRATE
        .fluid("glowing_water", BaseFlowingFluid::new)
        .properties(p -> p.lightEmission(7))
        .noBucket()
        .register();
```

---

## MenuBuilder

用于注册菜单（容器界面）。  
Used for registering menus (container screens).

```java
public class MenuBuilder<T extends AbstractContainerMenu, S extends Screen & MenuAccess<T>, P>
        extends AbstractBuilder<MenuType<?>, MenuType<T>, P, MenuBuilder<T, S, P>>
```

### 方法 / Methods

| 方法 / Method  | 描述 / Description                           |
|--------------|--------------------------------------------|
| `register()` | 返回 `MenuEntry<T>` / Returns `MenuEntry<T>` |

### 工厂接口 / Factory Interfaces

```java
// 标准菜单工厂 / Standard menu factory
MenuFactory<T>       // (type, windowId, inv) -> T

// Forge 扩展菜单工厂（支持缓冲区）/ Forge extended menu factory (with buffer)
ForgeMenuFactory<T>  // (type, windowId, inv, buffer) -> T

// 屏幕工厂 / Screen factory
MenuScreens.ScreenConstructor<M, S>  // (menu, inv, displayName) -> S
```

界面构造器通过 `ClientRegistries.MENU_SCREEN` 按菜单 ID 注册。服务端创建菜单或未附带数据时，`ForgeMenuFactory` 收到的缓冲区为 `null`。附加数据由 `MenuEntry.open` 传给 `writeClientSideData`。

The screen constructor registers under the menu ID in `ClientRegistries.MENU_SCREEN`. The `ForgeMenuFactory` buffer is `null` on the server or when no extra data is supplied. `MenuEntry.open` passes the extra data writer to `writeClientSideData`.

### 示例 / Example

```java
public static final MenuEntry<ChestMenu> MY_MENU = REGISTRATE
        .menu("my_menu",
            (type, windowId, inv) -> new ChestMenu(type, windowId, inv, new SimpleContainer(9), 1),
            () -> ContainerScreen::new)
        .register();
```
