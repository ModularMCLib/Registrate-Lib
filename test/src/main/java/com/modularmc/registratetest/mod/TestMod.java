package com.modularmc.registratetest.mod;

import com.modularmc.registrate.Registrate;
import com.modularmc.registrate.builders.BlockBuilder;
import com.modularmc.registrate.localization.DeclarationDefaults;
import com.modularmc.registrate.localization.MinecraftLocale;
import com.modularmc.registrate.localization.TextType;
import com.modularmc.registrate.localization.TranslationKey;
import com.modularmc.registrate.localization.annotation.EnUS;
import com.modularmc.registrate.localization.annotation.TransKey;
import com.modularmc.registrate.localization.annotation.TransPrefix;
import com.modularmc.registrate.localization.terminology.Domain;
import com.modularmc.registrate.localization.terminology.Terminology.GlossaryTerm;
import com.modularmc.registrate.localization.terminology.Terminology.MeasurementUnit;
import com.modularmc.registrate.providers.DataGenContext;
import com.modularmc.registrate.providers.core.ProviderType;
import com.modularmc.registrate.providers.generators.RegistrateItemModelGenerator;
import com.modularmc.registratetest.mod.localization.ChineseLocaleTestMod;
import com.modularmc.registratetest.mod.localization.ComponentTemplateExample;
import com.modularmc.registratetest.mod.localization.EnglishLabels;
import com.modularmc.registrate.util.DataIngredient;
import com.modularmc.registrate.util.entry.*;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.color.item.Constant;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.worldgen.biome.OverworldBiomes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TimelineTags;
import net.minecraft.util.ARGB;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.attribute.*;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.neoforged.testframework.conf.ClientConfiguration;
import net.neoforged.testframework.conf.Feature;
import net.neoforged.testframework.conf.FrameworkConfiguration;
import net.neoforged.testframework.impl.MutableTestFramework;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import org.jspecify.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/** 注册示例方块、物品、流体等内容，并为数据生成和游戏测试提供集成用例。 */
@Mod(TestMod.MOD_ID)
@TransPrefix(modId = TestMod.MOD_ID, namespace = ChineseLocaleTestMod.MOD_ID, valuePrefix = "gui.testmod")
public class TestMod {

    public static final String MOD_ID = "testmod";

    @TransKey(TestMod.CUSTOM_LANG)
    @EnUS("Test")
    public static final String CUSTOM_LANG = "testmod.custom.lang";

    @TransKey(TestMod.JAVA_DEFAULT_LABEL)
    @EnUS("Electric potential")
    public static final String JAVA_DEFAULT_LABEL = "gui.testmod.java_default_label";

    @TransPrefix(valuePrefix = "tier")
    @EnUS("Storage tier: %s")
    private static final String STORAGE_TIER = "storage";

    private static final GlossaryTerm POTENTIAL = new GlossaryTerm("electric_potential", "electric potential", List.of(Domain.PHYSICS), Map.of(MinecraftLocale.ZH_CN, "电势"));
    private static final DeclarationDefaults TECHNOLOGY = new DeclarationDefaults(List.of(Domain.ENGINEERING, Domain.PHYSICS), TextType.ITEM, List.of(POTENTIAL));

    /** 带菜单和方块实体的示例方块，用于覆盖关联条目和本地化标题。 */
    public static final class TestBlock extends Block implements EntityBlock {

        /** 使用注册构建器提供的最终属性创建示例方块。 */
        public TestBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(BlockStateProperties.CHEST_TYPE);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level worldIn, BlockPos pos, Player player, BlockHitResult hit) {
            if (!worldIn.isClientSide()) {
                player.openMenu(new MenuProvider() {

                    @Override
                    public AbstractContainerMenu createMenu(int windowId, Inventory inv, Player player) {
                        return new ChestMenu(MenuType.GENERIC_9x3, windowId, inv, TestMod.instance().testblockbe.get(worldIn, pos).orElseThrow(IllegalStateException::new), 3);
                    }

                    @Override
                    public Component getDisplayName() {
                        return Component.translatable(EnglishLabels.MENU_TITLE);
                    }
                });
            }
            return InteractionResult.SUCCESS;
        }

        /** 用示例模组注册的方块实体类型创建当前位置的实例。 */
        @Override
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return TestMod.instance().testblockbe.create(pos, state);
        }
    }

    private static class TestBlockEntity extends ChestBlockEntity {

        public TestBlockEntity(BlockEntityType<? extends TestBlockEntity> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }
    }

    private static class TestBlockEntityRenderer implements BlockEntityRenderer<TestBlockEntity, TestBlockEntityRenderer.RenderState> {

        private final ItemModelResolver itemModelResolver;

        public TestBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
            itemModelResolver = ctx.itemModelResolver();
        }

        @Override
        public RenderState createRenderState() {
            return new RenderState();
        }

        @Override
        public void extractRenderState(TestBlockEntity blockEntity, RenderState state, float partialTicks, Vec3 cameraPosition, @Nullable CrumblingOverlay breakProgress) {
            BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
            itemModelResolver.updateForTopItem(state.item, new ItemStack(Items.DIAMOND), ItemDisplayContext.GROUND, blockEntity.getLevel(), null, 0);
        }

        @Override
        public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, EntityRenderState.NO_OUTLINE);
            poseStack.popPose();
        }

        private static class RenderState extends BlockEntityRenderState {

            private final ItemStackRenderState item = new ItemStackRenderState();
        }
    }

    /** 用于测试自定义实体类型注册的猪实体。 */
    public static final class TestEntity extends Pig {

        /** 由已注册的实体工厂根据实体类型和目标世界构造实例。 */
        public TestEntity(EntityType<? extends Pig> p_i50250_1_, Level p_i50250_2_) {
            super(p_i50250_1_, p_i50250_2_);
        }
    }

    /** 允许相邻的源状态生成新源，并在方块注册完成后关联液体方块。 */
    public static final class TestFluid extends BaseFlowingFluid {

        public TestFluid(Fluid.Properties properties, @Nullable Supplier<? extends LiquidBlock> block) {
            super(properties, block);
        }

        @Override
        public boolean canConvertToSource(FluidState state, ServerLevel level, BlockPos pos) {
            return true;
        }
    }

    /** 用于示例自定义注册表的最小条目类型。 */
    public static final class TestCustomRegistryEntry {}

    private final Registrate registrate = Registrate.create(MOD_ID).sourceLocale(MinecraftLocale.EN_US).localizationDefaults(TECHNOLOGY);

    @VisibleForTesting
    public final RegistryEntry<CreativeModeTab, CreativeModeTab> testcreativetab = registrate.object("test_creative_mode_tab")
            .defaultCreativeTab(tab -> tab.withLabelColor(0xFF00AA00))
            .register();

    private final AtomicBoolean sawCallback = new AtomicBoolean();

    @VisibleForTesting
    public final ItemEntry<Item> testitem = registrate.object("testitem")
            .item(Item::new)
            .localization(text -> text.domain(Domain.PHYSICS).source("Testitem").translation(MinecraftLocale.ZH_CN, "测试物品"))
            .onRegister(item -> sawCallback.set(registrate.get("testitem", Registries.ITEM).get() == item))
            .properties(p -> p.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).build()))
            .tag(ItemTags.BEDS)
            .model(() -> (ctx, prov) -> prov.createWithExistingModel(ctx.getEntry(), prov.mcLoc("block/stone")))
            .tab(testcreativetab.key(), (ctx, modifier) -> modifier.accept(ctx))
            .register();

    @VisibleForTesting
    public final EntityEntry<TestEntity> testduplicatename = registrate.object("testitem")
            .entity(TestEntity::new, MobCategory.CREATURE)
            .attributes(Pig::createAttributes)
            .loot((tb, e) -> tb.add(e, LootTable.lootTable()))
            .renderer(() -> PigRenderer::new)
            .register();

    @VisibleForTesting
    public final BlockEntry<TestBlock> testblock = registrate.object("testblock")
            .block(TestBlock::new)
            .properties(BlockBehaviour.Properties::noOcclusion)
            .blockstate(() -> (ctx, prov) -> prov.create(ctx.getEntry(), prov.mcLoc("block/glass")))
            .transform(TestMod::applyDiamondDrop)
            .recipe((ctx, prov) -> {
                prov.shaped(RecipeCategory.MISC, ctx.getEntry())
                        .pattern("DDD").pattern("DED").pattern("DDD")
                        .define('D', Items.DIAMOND)
                        .define('E', Items.EGG)
                        .unlockedBy("has_egg", prov.has(Items.EGG))
                        .save(prov);

                prov.food(DataIngredient.items(ctx), RecipeCategory.MISC, CookingBookCategory.MISC, () -> Blocks.DIAMOND_BLOCK, 1f);
            })
            .tag(BlockTags.SUPPORTS_BAMBOO, BlockTags.DRAGON_IMMUNE)
            .tag(BlockTags.WITHER_IMMUNE)
            .color(() -> () -> List.of(BlockTintSources.constant(0xFFFF0000)))
            .item()
            .model(() -> Client::testBlockModel)
            .build()
            .blockEntity(TestBlockEntity::new)
            .renderer(() -> TestBlockEntityRenderer::new)
            .build()
            .register();

    @VisibleForTesting
    public final KotlinRegistrations kotlinEntries = new KotlinRegistrations(registrate);

    @VisibleForTesting
    public final ItemEntry<BlockItem> testblockitem = ItemEntry.cast(testblock.getSibling(Registries.ITEM));
    @VisibleForTesting
    public final BlockEntityEntry<ChestBlockEntity> testblockbe = BlockEntityEntry.cast(testblock.getSibling(Registries.BLOCK_ENTITY_TYPE));

    @VisibleForTesting
    public final EntityEntry<TestEntity> testentity = registrate.object("testentity")
            .entity(TestEntity::new, MobCategory.CREATURE)
            .attributes(Pig::createAttributes)
            .renderer(() -> PigRenderer::new)
            .spawnPlacement(SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR)
            .spawnEgg(egg -> egg.model(() -> (ctx, prov) -> prov.generateFlatItem(ctx.getEntry(), prov.modItemTexture(ctx.getName()))))
            .loot((prov, type) -> prov.add(type, LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(LootItem.lootTableItem(Items.DIAMOND)
                                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3)))
                                    .apply(EnchantedCountIncreaseFunction.lootingMultiplier(
                                            prov.lookup(Registries.ENCHANTMENT), ContextFloatProviders.between(0.0F, 2.0F)))))))
            .tag(EntityTypeTags.RAIDERS)
            .register();
    @VisibleForTesting
    public final ItemEntry<SpawnEggItem> testentitySpawnEgg = ItemEntry.cast(registrate.get("testentity_spawn_egg", Registries.ITEM));

    @VisibleForTesting
    public final FluidEntry<TestFluid> testfluid = registrate.object("testfluid")
            .fluid(
                    Identifier.withDefaultNamespace("block/water_flow"),
                    Identifier.withDefaultNamespace("block/lava_still"),
                    TestFluid::new)
            .properties(p -> p.lightEmission(15))
            .noBucket()
            .register();

    @VisibleForTesting
    public final FluidEntry<TestFluid> testbucketfluid = registrate.object("testbucketfluid")
            .fluid(
                    Identifier.withDefaultNamespace("block/water_still"),
                    Identifier.withDefaultNamespace("block/water_flow"),
                    TestFluid::new)
            .properties(p -> p.lightEmission(7))
            .register();

    @VisibleForTesting
    public final MenuEntry<ChestMenu> testmenu = registrate.object("testmenu")
            .menu((type, windowId, inv) -> new ChestMenu(type, windowId, inv, new SimpleContainer(9 * 9), 9), () -> ContainerScreen::new)
            .register();

    @VisibleForTesting
    public final ResourceKey<Registry<TestCustomRegistryEntry>> CUSTOM_REGISTRY = registrate.makeRegistry("custom", RegistryBuilder::new);
    @VisibleForTesting
    public final RegistryEntry<TestCustomRegistryEntry, TestCustomRegistryEntry> testcustom = registrate.object("testcustom")
            .simple(CUSTOM_REGISTRY, TestCustomRegistryEntry::new);

    private static <T extends Block, P> BlockBuilder<T, P> applyDiamondDrop(BlockBuilder<T, P> builder) {
        return builder.loot((prov, block) -> prov.dropOther(block, Items.DIAMOND));
    }

    private static TestMod INSTANCE;

    /** 初始化示例模组，登记数据生成回调、运行时订阅和游戏测试。 */
    public TestMod(IEventBus eventBus, ModContainer container) {
        INSTANCE = this;
        registrate.export().localization()
                .path(Path.of("build", "localization", "testmod.json"))
                .build();

        var terminology = registrate.terminology();
        terminology.register(Domain.PHYSICS);
        terminology.register(POTENTIAL);
        terminology.register(new MeasurementUnit("volt", "V", Map.of(MinecraftLocale.EN_US, "volt", MinecraftLocale.ZH_CN, "伏特")));
        registrate.addLocalization(new TranslationKey(MOD_ID, "gui.testmod.voltage"),
                text -> text.type(TextType.GUI_LABEL)
                        .source("Voltage: %s V").translation(MinecraftLocale.ZH_CN, "电压：%1$s V"));
        ComponentTemplateExample.declare(registrate);
        registrate.addRawLang("testmod.custom.lang.with_placeholders1", "Placeholder 1 %s Placeholder 2 %s");
        registrate.addRawLang("testmod.custom.lang.with_placeholders2", "Placeholder 1 %s Placeholder 2 %2$s Placeholder 3 %s");
        registrate.addRawLang("testmod.custom.lang.brackets", "(Bracket 1) [Bracket 2] {Bracket 3} <Bracket 4> ◁Bracket 5▷");
        registrate.addRawLang("testmod.custom.lang.slashes", "/commmands look good and here is a backslash \\");
        registrate.addLang("tooltip", testblock.getId(), "Egg.");
        registrate.addLang("item", testitem.getId(), "testextra", "Magic!");
        var rootAdvancement = Identifier.fromNamespaceAndPath(MOD_ID, "root");
        var advancementTitle = registrate.addLang("advancements", rootAdvancement, "title", "Test Advancement");
        var advancementDescription = registrate.addLang("advancements", rootAdvancement, "description", "Get an egg.");
        registrate.addDataGenerator(ProviderType.ADVANCEMENT, adv -> Advancement.Builder.advancement()
                .addCriterion("has_egg", InventoryChangeTrigger.TriggerInstance.hasItems(Items.EGG))
                .rootDisplay(Items.EGG,
                        advancementTitle, advancementDescription,
                        Identifier.withDefaultNamespace("gui/advancements/backgrounds/stone"), AdvancementType.TASK, true, true, false)
                .save(adv, rootAdvancement.toString()));
        registrate.addDataGenerator(ProviderType.DYNAMIC, entries -> {
            // 使用同一轮数据包引导注册维度类型和维度。
            // 使用下方命令传送到这个维度。
            // /execute as @s in testmod:test_dimension run tp @s 0 64 0
            // 打开调试界面，查看当前所在的维度。
            // 维度名称显示在 `Chunks[C]` 和 `Chunk[S]` 的下方。
            var testDimensionTypeKey = ResourceKey.create(Registries.DIMENSION_TYPE, Identifier.fromNamespaceAndPath("testmod", "test_dimension_type"));

            entries
                    // 自定义维度类型沿用近似主世界的环境设置。
                    .add(Registries.DIMENSION_TYPE, context -> context.register(
                            testDimensionTypeKey,
                            new DimensionType(
                                    /* 是否固定时间 */ false,
                                    /* 是否有天空 */ true,
                                    /* 是否有顶层 */ false,
                                    /* 是否有末影龙战斗 */ false,
                                    /* 坐标缩放比例 */ 1D,
                                    /* 最低纵坐标 */ -64,
                                    /* 世界高度 */ 384,
                                    /* 可用逻辑高度 */ 384,
                                    /* 永燃方块标签 */ context.lookup(Registries.BLOCK).getOrThrow(BlockTags.INFINIBURN_OVERWORLD),
                                    /* 环境光亮度 */ 0F,
                                    new DimensionType.MonsterSettings(
                                            /* 怪物生成的光照判定 */ UniformInt.of(0, 7),
                                            /* 怪物生成的方块光照上限 */ 0),
                                    DimensionType.Skybox.OVERWORLD,
                                    CardinalLighting.Type.DEFAULT,
                                    EnvironmentAttributeMap.builder()
                                            .set(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(0xffc0d8ff))
                                            .set(EnvironmentAttributes.SKY_COLOR, ARGB.vector3fFromRGB24(OverworldBiomes.calculateSkyColor(0.8F)))
                                            .set(EnvironmentAttributes.AMBIENT_LIGHT_COLOR, ARGB.vector3fFromRGB24(0xff0a0a0a))
                                            .set(EnvironmentAttributes.CLOUD_COLOR, ARGB.vector4fFromARGB32(ARGB.white(0.8F)))
                                            .set(EnvironmentAttributes.CLOUD_HEIGHT, 192.33f)
                                            .set(EnvironmentAttributes.BACKGROUND_MUSIC, BackgroundMusic.OVERWORLD)
                                            .set(EnvironmentAttributes.BED_RULE, BedRule.CAN_SLEEP_WHEN_DARK)
                                            .set(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, false)
                                            .set(EnvironmentAttributes.NETHER_PORTAL_SPAWNS_PIGLINS, true)
                                            .set(EnvironmentAttributes.AMBIENT_SOUNDS, AmbientSounds.LEGACY_CAVE_SETTINGS)
                                            .build(),
                                    context.lookup(Registries.TIMELINE).getOrThrow(TimelineTags.IN_OVERWORLD),
                                    Optional.of(context.lookup(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD)))))
                    // 为上面定义的维度类型注册自定义维度。
                    // 整个维度只使用平原生物群系。
                    .add(Registries.LEVEL_STEM, context -> {
                        var plains = context.lookup(Registries.BIOME).getOrThrow(Biomes.PLAINS);
                        var testDimensionType = context.lookup(Registries.DIMENSION_TYPE).getOrThrow(testDimensionTypeKey);
                        var overworldNoiseSettings = context.lookup(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD);

                        context.register(
                                ResourceKey.create(Registries.LEVEL_STEM, Identifier.fromNamespaceAndPath("testmod", "test_dimension")),
                                new LevelStem(
                                        testDimensionType,
                                        new NoiseBasedChunkGenerator(
                                                new FixedBiomeSource(plains),
                                                overworldNoiseSettings)));
                    });
        });

        eventBus.addListener(this::onCommonSetup);

        // 为普通游戏运行配置启用游戏测试。
        final MutableTestFramework framework = FrameworkConfiguration
                .builder(Identifier.fromNamespaceAndPath(MOD_ID, "tests"))
                .clientConfiguration(() -> ClientConfiguration.builder()
                        .toggleOverlayKey(InputConstants.KEY_O)
                        .openManagerKey(InputConstants.KEY_M)
                        .build())
                .enable(Feature.CLIENT_SYNC, Feature.TEST_STORE)
                .build()
                .create();

        framework.init(eventBus, container);

        NeoForge.EVENT_BUS.addListener((final RegisterCommandsEvent event) -> {
            final LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal("tests");
            framework.registerCommands(node);
            event.getDispatcher().register(node);
        });
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        if (!sawCallback.get()) {
            throw new IllegalStateException("Register callback not fired!");
        }

        testblock.asStackTemplate();
        testitem.is(Items.SNOWBALL);
        testblockitem.is(Items.STONE);
        testblockbe.is(BlockEntityTypes.CHEST);
        // testbiome.is(Feature.BAMBOO); // 此用法无法通过编译
        if (testfluid.getBucket().isPresent()) throw new IllegalStateException("Expected no bucket entry for test fluid");
        if (testfluid.getSiblingOptional(Registries.ITEM).isPresent()) throw new IllegalStateException("Expected no item sibling for test fluid");
        if (testfluid.getBlock().orElseThrow().fluid != testfluid.get()) throw new IllegalStateException("Expected the registered liquid block");
        if (!testfluid.getSource().isSourceOfType(testfluid.get())) throw new IllegalStateException("Expected canonical fluid source");
        if (testbucketfluid.getBucket().isEmpty()) throw new IllegalStateException("Expected a generated bucket entry for test bucket fluid");
    }

    private static class Client {

        private static void testBlockModel(DataGenContext<Item, BlockItem> context, RegistrateItemModelGenerator provider) {
            provider.generateTintedModel(context.get(), provider.mcLoc("item/egg"), new Constant(0xFFFF0000));
        }
    }

    /** 返回 NeoForge 在模组加载期间创建的示例模组实例。 */
    public static TestMod instance() {
        return INSTANCE;
    }

    /** 返回 Java 和 Kotlin 示例条目共用的 Registrate 实例，供集成测试查询。 */
    @VisibleForTesting
    public Registrate registrate() {
        return registrate;
    }
}
