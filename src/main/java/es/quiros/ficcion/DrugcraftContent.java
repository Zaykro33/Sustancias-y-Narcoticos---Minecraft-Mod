package es.quiros.ficcion;

import es.quiros.ficcion.block.EightStageCropBlock;
import es.quiros.ficcion.block.DecorativeFlowerBlock;
import es.quiros.ficcion.block.FruitOnTreeBlock;
import es.quiros.ficcion.block.FruitSaplingBlock;
import es.quiros.ficcion.block.NuclearBlock;
import es.quiros.ficcion.block.StationBlock;
import es.quiros.ficcion.block.StationKind;
import es.quiros.ficcion.block.TieredTntBlock;
import es.quiros.ficcion.item.CigaretteItem;
import es.quiros.ficcion.item.DrugcraftConsumableItem;
import es.quiros.ficcion.item.NuclearSprayItem;
import es.quiros.ficcion.item.VapeItem;
import es.quiros.ficcion.item.VapeRefillItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.PillarBlock;
import net.minecraft.item.AliasedBlockItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class DrugcraftContent {
    private DrugcraftContent() { }

    private static Block registerBlock(String id, Block block) {
        return Registry.register(Registries.BLOCK, new Identifier(FiccionMod.MOD_ID, id), block);
    }
    private static Item registerItem(String id, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(FiccionMod.MOD_ID, id), item);
    }
    private static Block.Settings cropSettings() {
        return FabricBlockSettings.copyOf(Blocks.WHEAT).ticksRandomly().nonOpaque().noCollision().breakInstantly();
    }
    private static Block.Settings fruitSettings() {
        return FabricBlockSettings.copyOf(Blocks.SWEET_BERRY_BUSH).ticksRandomly().nonOpaque().noCollision().strength(0.1f);
    }

    public static final SoundEvent NUCLEAR_BOOM = Registry.register(Registries.SOUND_EVENT,
            new Identifier(FiccionMod.MOD_ID, "nuclear_boom"),
            SoundEvent.of(new Identifier(FiccionMod.MOD_ID, "nuclear_boom")));

    public static final Block STRAWBERRY_CROP = registerBlock("cultivo_fresa",
            new EightStageCropBlock(cropSettings(), () -> DrugcraftContent.STRAWBERRY_SEEDS, () -> DrugcraftContent.STRAWBERRY));
    public static final Block HOT_PEPPER_CROP = registerBlock("cultivo_pimiento_picante",
            new EightStageCropBlock(cropSettings(), () -> DrugcraftContent.HOT_PEPPER_SEEDS, () -> DrugcraftContent.HOT_PEPPER));
    public static final Block BROCCOLI_CROP = registerBlock("cultivo_brocoli",
            new EightStageCropBlock(cropSettings(), () -> DrugcraftContent.BROCCOLI_SEEDS, () -> DrugcraftContent.BROCCOLI));
    public static final Block LETTUCE_CROP = registerBlock("cultivo_lechuga",
            new EightStageCropBlock(cropSettings(), () -> DrugcraftContent.LETTUCE_SEEDS, () -> DrugcraftContent.LETTUCE));
    public static final Block RADIOACTIVE_LETTUCE_CROP = registerBlock("cultivo_lechuga_radiactiva",
            new EightStageCropBlock(cropSettings(), () -> DrugcraftContent.RADIOACTIVE_LETTUCE_SEEDS, () -> DrugcraftContent.RADIOACTIVE_LETTUCE));

    public static final Block MYSTIC_FLOWER = registerBlock("flor_mistica", new DecorativeFlowerBlock(
            FabricBlockSettings.copyOf(Blocks.POPPY).strength(0.1f).nonOpaque()));

    public static final Block LEMON_LOG = registerBlock("tronco_limonero",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.OAK_LOG).mapColor(MapColor.YELLOW)));
    public static final Block LEMON_LEAVES = registerBlock("hojas_limonero",
            new LeavesBlock(FabricBlockSettings.copyOf(Blocks.OAK_LEAVES)));
    public static final FruitOnTreeBlock LEMON_FRUIT_BLOCK = (FruitOnTreeBlock) registerBlock("fruto_limonero",
            new FruitOnTreeBlock(fruitSettings(), () -> DrugcraftContent.LEMON, () -> null, 0));
    public static final Block LEMON_SAPLING = registerBlock("planton_limonero",
            new FruitSaplingBlock(FabricBlockSettings.copyOf(Blocks.OAK_SAPLING).ticksRandomly().nonOpaque(),
                    LEMON_LOG, LEMON_LEAVES, LEMON_FRUIT_BLOCK));

    public static final Block BANANA_LOG = registerBlock("tronco_platanero",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.OAK_LOG).mapColor(MapColor.YELLOW)));
    public static final Block BANANA_LEAVES = registerBlock("hojas_platanero",
            new LeavesBlock(FabricBlockSettings.copyOf(Blocks.OAK_LEAVES)));
    public static final FruitOnTreeBlock BANANA_FRUIT_BLOCK = (FruitOnTreeBlock) registerBlock("fruto_platanero",
            new FruitOnTreeBlock(fruitSettings(), () -> DrugcraftContent.BANANA, () -> null, 0));
    public static final Block BANANA_SAPLING = registerBlock("planton_platanero",
            new FruitSaplingBlock(FabricBlockSettings.copyOf(Blocks.OAK_SAPLING).ticksRandomly().nonOpaque(),
                    BANANA_LOG, BANANA_LEAVES, BANANA_FRUIT_BLOCK));

    public static final Block DRAGONFRUIT_LOG = registerBlock("tronco_fruta_dragon",
            new PillarBlock(FabricBlockSettings.copyOf(Blocks.OAK_LOG).mapColor(MapColor.DARK_GREEN)));
    public static final Block DRAGONFRUIT_LEAVES = registerBlock("hojas_fruta_dragon",
            new LeavesBlock(FabricBlockSettings.copyOf(Blocks.OAK_LEAVES)));
    public static final FruitOnTreeBlock DRAGONFRUIT_BLOCK = (FruitOnTreeBlock) registerBlock("fruto_arbol_dragon",
            new FruitOnTreeBlock(fruitSettings(), () -> DrugcraftContent.DRAGONFRUIT, () -> DrugcraftContent.DRAGONFRUIT_SEEDS, 1));
    public static final Block DRAGONFRUIT_SAPLING = registerBlock("planton_fruta_dragon",
            new FruitSaplingBlock(FabricBlockSettings.copyOf(Blocks.OAK_SAPLING).ticksRandomly().nonOpaque(),
                    DRAGONFRUIT_LOG, DRAGONFRUIT_LEAVES, DRAGONFRUIT_BLOCK));

    public static final Item LEMON_LOG_ITEM = blockItem("tronco_limonero", LEMON_LOG);
    public static final Item LEMON_LEAVES_ITEM = blockItem("hojas_limonero", LEMON_LEAVES);
    public static final Item BANANA_LOG_ITEM = blockItem("tronco_platanero", BANANA_LOG);
    public static final Item BANANA_LEAVES_ITEM = blockItem("hojas_platanero", BANANA_LEAVES);
    public static final Item DRAGONFRUIT_LOG_ITEM = blockItem("tronco_fruta_dragon", DRAGONFRUIT_LOG);
    public static final Item DRAGONFRUIT_LEAVES_ITEM = blockItem("hojas_fruta_dragon", DRAGONFRUIT_LEAVES);

    public static final Block NUCLEAR_BLOCK = registerBlock("bloque_nuclear", new NuclearBlock(
            FabricBlockSettings.create().mapColor(MapColor.DARK_GREEN).strength(1.4f)
                    .luminance(state -> state.get(NuclearBlock.HAS_LIQUID) ? 7 : 3)
                    .sounds(BlockSoundGroup.AMETHYST_BLOCK)));

    public static final Block SUPER_TNT = registerBlock("super_tnt", new TieredTntBlock(
            FabricBlockSettings.copyOf(Blocks.TNT), TieredTntBlock.Tier.SUPER, 8));
    public static final Block MEGA_TNT = registerBlock("mega_tnt", new TieredTntBlock(
            FabricBlockSettings.copyOf(Blocks.TNT), TieredTntBlock.Tier.MEGA, 20));
    public static final Block HYPER_TNT = registerBlock("hiper_tnt", new TieredTntBlock(
            FabricBlockSettings.copyOf(Blocks.TNT), TieredTntBlock.Tier.HYPER, 40));
    public static final Block NUCLEAR_TNT = registerBlock("bomba_nuclear", new TieredTntBlock(
            FabricBlockSettings.copyOf(Blocks.TNT).luminance(3), TieredTntBlock.Tier.NUCLEAR, 400));

    public static final StationBlock MORTAR = (StationBlock) registerBlock("mortero", station(StationKind.MORTAR));
    public static final StationBlock PASTRY_OVEN = (StationBlock) registerBlock("horno_de_reposteria", station(StationKind.PASTRY_OVEN));
    public static final StationBlock ADVANCED_MIXER = (StationBlock) registerBlock("mesa_de_mezclas_avanzadas", station(StationKind.ADVANCED_MIXER));
    public static final StationBlock LABORATORY = (StationBlock) registerBlock("mesa_de_laboratorio", station(StationKind.LABORATORY));
    public static final StationBlock JOINT_TABLE = (StationBlock) registerBlock("mesa_de_porros", station(StationKind.JOINT_TABLE));
    public static final StationBlock DNA_TABLE = (StationBlock) registerBlock("mesa_de_modificacion_adn", station(StationKind.DNA_TABLE));
    public static final StationBlock AGRICULTURAL_TABLE = (StationBlock) registerBlock("mesa_de_mezclas_agricolas", station(StationKind.AGRICULTURAL_TABLE));

    private static StationBlock station(StationKind kind) {
        return new StationBlock(FabricBlockSettings.copyOf(Blocks.CRAFTING_TABLE).strength(2.4f)
                .sounds(BlockSoundGroup.WOOD), kind);
    }

    public static final Item STRAWBERRY = registerItem("fresa", new Item(new Item.Settings().food(
            new net.minecraft.item.FoodComponent.Builder().hunger(2).saturationModifier(0.3f).build())));
    public static final Item STRAWBERRY_SEEDS = registerItem("semillas_fresa", new AliasedBlockItem(STRAWBERRY_CROP, new Item.Settings()));
    public static final Item HOT_PEPPER = registerItem("pimiento_picante", new Item(new Item.Settings().food(
            new net.minecraft.item.FoodComponent.Builder().hunger(1).saturationModifier(0.2f).build())));
    public static final Item HOT_PEPPER_SEEDS = registerItem("semillas_pimiento_picante", new AliasedBlockItem(HOT_PEPPER_CROP, new Item.Settings()));
    public static final Item BROCCOLI = registerItem("brocoli", new Item(new Item.Settings().food(
            new net.minecraft.item.FoodComponent.Builder().hunger(3).saturationModifier(0.4f).build())));
    public static final Item BROCCOLI_SEEDS = registerItem("semillas_brocoli", new AliasedBlockItem(BROCCOLI_CROP, new Item.Settings()));
    public static final Item LETTUCE = registerItem("lechuga", new Item(new Item.Settings().food(
            new net.minecraft.item.FoodComponent.Builder().hunger(2).saturationModifier(0.3f).build())));
    public static final Item LETTUCE_SEEDS = registerItem("semillas_lechuga", new AliasedBlockItem(LETTUCE_CROP, new Item.Settings()));
    public static final Item RADIOACTIVE_LETTUCE = registerItem("lechuga_radiactiva", new Item(new Item.Settings()));
    public static final Item RADIOACTIVE_LETTUCE_SEEDS = registerItem("semillas_lechuga_radiactiva",
            new AliasedBlockItem(RADIOACTIVE_LETTUCE_CROP, new Item.Settings()));

    public static final Item MYSTIC_FLOWER_ITEM = registerItem("flor_mistica",
            new BlockItem(MYSTIC_FLOWER, new Item.Settings()));
    public static final Item LEMON = registerItem("limon", new Item(new Item.Settings().food(
            new net.minecraft.item.FoodComponent.Builder().hunger(2).saturationModifier(0.3f).build())));
    public static final Item BANANA = registerItem("platano", new Item(new Item.Settings().food(
            new net.minecraft.item.FoodComponent.Builder().hunger(3).saturationModifier(0.4f).build())));
    public static final Item DRAGONFRUIT = registerItem("fruta_del_dragon", new Item(new Item.Settings().food(
            new net.minecraft.item.FoodComponent.Builder().hunger(4).saturationModifier(0.6f).build())));
    public static final Item LEMON_SEEDS = registerItem("semillas_limonero", new AliasedBlockItem(LEMON_SAPLING, new Item.Settings()));
    public static final Item BANANA_SEEDS = registerItem("semillas_platanero", new AliasedBlockItem(BANANA_SAPLING, new Item.Settings()));
    public static final Item DRAGONFRUIT_SEEDS = registerItem("semillas_fruta_dragon", new AliasedBlockItem(DRAGONFRUIT_SAPLING, new Item.Settings()));
    public static final Item MUTANT_DRAGON_FRUIT = registerItem("fruta_dragon_mutante", new Item(new Item.Settings()));

    public static final Item VAPE_STRAWBERRY = registerItem("vaper_fresa",
            new VapeItem(new Item.Settings().maxDamage(80), VapeItem.Flavour.STRAWBERRY));
    public static final Item VAPE_EMPTY = registerItem("vaper_vacio", new Item(new Item.Settings().maxCount(1)));
    public static final Item VAPE_REFILL_LEMON = registerItem("recarga_vaper_limon",
            new VapeRefillItem(new Item.Settings().maxCount(16), VapeItem.Flavour.LEMON));
    public static final Item VAPE_REFILL_STRAWBERRY = registerItem("recarga_vaper_fresa",
            new VapeRefillItem(new Item.Settings().maxCount(16), VapeItem.Flavour.STRAWBERRY));
    public static final Item VAPE_REFILL_WATERMELON = registerItem("recarga_vaper_sandia",
            new VapeRefillItem(new Item.Settings().maxCount(16), VapeItem.Flavour.WATERMELON));

    public static final Item MAGIC_MUSHROOM = es.quiros.ficcion.item.ModItems.MAGIC_MUSHROOM;
    public static final Item MUSHROOM_JOINT = es.quiros.ficcion.item.ModItems.MUSHROOM_JOINT;
    public static final Item STIMULANT_POWDER = es.quiros.ficcion.item.ModItems.STIMULANT_POWDER;
    public static final Item ELIXIR_MYSTICO = registerItem("elixir_mistico",
            new DrugcraftConsumableItem(new Item.Settings(), DrugcraftConsumableItem.Kind.ELIXIR));
    public static final Item BANANA_CANDY = registerItem("caramelo_paranormal_platano",
            new DrugcraftConsumableItem(new Item.Settings(), DrugcraftConsumableItem.Kind.BANANA_CANDY));
    public static final Item PEPPER_CANDY = registerItem("caramelo_paranormal_picante",
            new DrugcraftConsumableItem(new Item.Settings(), DrugcraftConsumableItem.Kind.PEPPER_CANDY));
    public static final Item BROCCOLI_CANDY = registerItem("caramelo_paranormal_brocoli",
            new DrugcraftConsumableItem(new Item.Settings(), DrugcraftConsumableItem.Kind.BROCCOLI_CANDY));
    public static final Item INJECTION_JOY = registerItem("inyeccion_de_alegria", new Item(new Item.Settings()));
    public static final Item REINCARNATION_PILLS = registerItem("pastillas_de_reencarnacion", new Item(new Item.Settings()));
    public static final Item RADIOACTIVE_LIQUID_BOTTLE = registerItem("liquido_nuclear", new Item(new Item.Settings()));
    public static final Item RADIOACTIVE_ACID = registerItem("acido_radiactivo",
            new DrugcraftConsumableItem(new Item.Settings(), DrugcraftConsumableItem.Kind.RADIOACTIVE_ACID));
    public static final Item NUCLEAR_SPRAY = registerItem("spray_nuclear", new NuclearSprayItem(new Item.Settings()));
    public static final Item KRYPTO_JOINT = registerItem("porro_de_kriptohuana",
            new DrugcraftConsumableItem(new Item.Settings(), DrugcraftConsumableItem.Kind.KRYPTO_JOINT));
    public static final Item RADIOACTIVE_CRYSTAL = registerItem("cristal_radiactivo", new Item(new Item.Settings()));
    public static final Item SPICY_POWDER = registerItem("polvos_picantes", new Item(new Item.Settings()));
    public static final Item REINCARNATION_MEAT = registerItem("carne_de_reencarnacion", new Item(new Item.Settings()));
    public static final Item HORSE_MILK = registerItem("lefilla_de_caballo", new Item(new Item.Settings().maxCount(16)));

    public static final Item CIGARETTE = registerItem("cigarrillo",
            new CigaretteItem(new Item.Settings(), CigaretteItem.Variant.NORMAL));
    public static final Item CIGARETTE_FIRE = registerItem("cigarrillo_flor_roja",
            new CigaretteItem(new Item.Settings(), CigaretteItem.Variant.FIRE));
    public static final Item CIGARETTE_POISON = registerItem("cigarrillo_flor_verde",
            new CigaretteItem(new Item.Settings(), CigaretteItem.Variant.POISON));
    public static final Item CIGARETTE_WATER = registerItem("cigarrillo_flor_azul",
            new CigaretteItem(new Item.Settings(), CigaretteItem.Variant.WATER));

    public static final Item SUPER_TNT_ITEM = registerItem("super_tnt", new BlockItem(SUPER_TNT, new Item.Settings()));
    public static final Item MEGA_TNT_ITEM = registerItem("mega_tnt", new BlockItem(MEGA_TNT, new Item.Settings()));
    public static final Item HYPER_TNT_ITEM = registerItem("hiper_tnt", new BlockItem(HYPER_TNT, new Item.Settings()));
    public static final Item NUCLEAR_TNT_ITEM = registerItem("bomba_nuclear", new BlockItem(NUCLEAR_TNT, new Item.Settings()));
    public static final Item NUCLEAR_BLOCK_ITEM = registerItem("bloque_nuclear", new BlockItem(NUCLEAR_BLOCK, new Item.Settings()));

    public static final Item MORTAR_ITEM = blockItem("mortero", MORTAR);
    public static final Item PASTRY_OVEN_ITEM = blockItem("horno_de_reposteria", PASTRY_OVEN);
    public static final Item ADVANCED_MIXER_ITEM = blockItem("mesa_de_mezclas_avanzadas", ADVANCED_MIXER);
    public static final Item LABORATORY_ITEM = blockItem("mesa_de_laboratorio", LABORATORY);
    public static final Item JOINT_TABLE_ITEM = blockItem("mesa_de_porros", JOINT_TABLE);
    public static final Item DNA_TABLE_ITEM = blockItem("mesa_de_modificacion_adn", DNA_TABLE);
    public static final Item AGRICULTURAL_TABLE_ITEM = blockItem("mesa_de_mezclas_agricolas", AGRICULTURAL_TABLE);

    private static Item blockItem(String id, Block block) { return registerItem(id, new BlockItem(block, new Item.Settings())); }

    public static Item stationItem(StationKind kind) {
        return switch (kind) {
            case CIGARETTE_TABLE -> es.quiros.ficcion.item.ModItems.CIGARETTE_TABLE;
            case MIXING_TABLE -> es.quiros.ficcion.item.ModItems.MIXING_TABLE;
            case MORTAR -> MORTAR_ITEM;
            case PASTRY_OVEN -> PASTRY_OVEN_ITEM;
            case ADVANCED_MIXER -> ADVANCED_MIXER_ITEM;
            case LABORATORY -> LABORATORY_ITEM;
            case JOINT_TABLE -> JOINT_TABLE_ITEM;
            case DNA_TABLE -> DNA_TABLE_ITEM;
            case AGRICULTURAL_TABLE -> AGRICULTURAL_TABLE_ITEM;
        };
    }

    public static Item vapeItem(VapeItem.Flavour flavour) {
        return switch (flavour) {
            case WATERMELON -> es.quiros.ficcion.item.ModItems.VAPE_WATERMELON;
            case BERRY -> es.quiros.ficcion.item.ModItems.VAPE_BERRY;
            case LEMON -> es.quiros.ficcion.item.ModItems.VAPE_LEMON;
            case STRAWBERRY -> VAPE_STRAWBERRY;
        };
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> {
            entries.add(MYSTIC_FLOWER_ITEM);
            entries.add(LEMON_LOG_ITEM); entries.add(LEMON_LEAVES_ITEM);
            entries.add(BANANA_LOG_ITEM); entries.add(BANANA_LEAVES_ITEM);
            entries.add(DRAGONFRUIT_LOG_ITEM); entries.add(DRAGONFRUIT_LEAVES_ITEM);
            entries.add(STRAWBERRY_SEEDS); entries.add(HOT_PEPPER_SEEDS); entries.add(BROCCOLI_SEEDS);
            entries.add(LETTUCE_SEEDS); entries.add(RADIOACTIVE_LETTUCE_SEEDS);
            entries.add(LEMON_SEEDS); entries.add(BANANA_SEEDS); entries.add(DRAGONFRUIT_SEEDS);
            entries.add(LEMON); entries.add(BANANA); entries.add(DRAGONFRUIT);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> {
            entries.add(STRAWBERRY); entries.add(HOT_PEPPER); entries.add(BROCCOLI); entries.add(LETTUCE);
            entries.add(RADIOACTIVE_LETTUCE); entries.add(MUTANT_DRAGON_FRUIT);
            entries.add(VAPE_STRAWBERRY);
            entries.add(ELIXIR_MYSTICO); entries.add(BANANA_CANDY); entries.add(PEPPER_CANDY); entries.add(BROCCOLI_CANDY);
            entries.add(RADIOACTIVE_ACID); entries.add(KRYPTO_JOINT); entries.add(CIGARETTE); entries.add(CIGARETTE_FIRE);
            entries.add(CIGARETTE_POISON); entries.add(CIGARETTE_WATER); entries.add(HORSE_MILK);
            entries.add(INJECTION_JOY); entries.add(REINCARNATION_PILLS);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(RADIOACTIVE_LIQUID_BOTTLE); entries.add(NUCLEAR_SPRAY); entries.add(RADIOACTIVE_CRYSTAL);
            entries.add(SPICY_POWDER); entries.add(REINCARNATION_MEAT); entries.add(VAPE_EMPTY);
            entries.add(VAPE_REFILL_LEMON); entries.add(VAPE_REFILL_STRAWBERRY); entries.add(VAPE_REFILL_WATERMELON);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(MORTAR_ITEM); entries.add(PASTRY_OVEN_ITEM); entries.add(ADVANCED_MIXER_ITEM);
            entries.add(LABORATORY_ITEM); entries.add(JOINT_TABLE_ITEM); entries.add(DNA_TABLE_ITEM);
            entries.add(AGRICULTURAL_TABLE_ITEM); entries.add(SUPER_TNT_ITEM); entries.add(MEGA_TNT_ITEM);
            entries.add(HYPER_TNT_ITEM); entries.add(NUCLEAR_TNT_ITEM); entries.add(NUCLEAR_BLOCK_ITEM);
        });
        FiccionMod.LOGGER.info("Contenido de la actualización Drugcraft registrado");
    }
}
