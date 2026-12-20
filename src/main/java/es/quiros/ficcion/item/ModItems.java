package es.quiros.ficcion.item;

import es.quiros.ficcion.FiccionMod;
import es.quiros.ficcion.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.village.TradeOffer;

public final class ModItems {
    public static final Item VAPE_WATERMELON = register("vaper_sandia", new VapeItem(new Item.Settings().maxDamage(80), VapeItem.Flavour.WATERMELON));
    public static final Item VAPE_BERRY = register("vaper_frutos_del_bosque", new VapeItem(new Item.Settings().maxDamage(80), VapeItem.Flavour.BERRY));
    public static final Item VAPE_LEMON = register("vaper_limon", new VapeItem(new Item.Settings().maxDamage(80), VapeItem.Flavour.LEMON));
    public static final Item VAPE_REFILL = register("recarga_vaper", new VapeRefillItem(new Item.Settings().maxCount(16)));
    public static final Item MUSHROOM_SEEDS = register("semillas_misticas", new Item(new Item.Settings()));
    public static final Item MAGIC_MUSHROOM = register("seta_mistica", new Item(new Item.Settings()));
    public static final Item MUSHROOM_JOINT = register("cigarrillo_de_seta", new TimedConsumableItem(new Item.Settings().maxCount(16), TimedConsumableItem.Kind.MUSHROOM));
    public static final Item NARCOTIC_BERRIES = register("bayas_efervescentes", new Item(new Item.Settings()));
    public static final Item MIXING_POWDER = register("polvos_de_mezcla", new Item(new Item.Settings()));
    public static final Item STIMULANT_POWDER = register("polvo_efervescente", new TimedConsumableItem(new Item.Settings().maxCount(16), TimedConsumableItem.Kind.OVERLOAD));

    public static final Item MUSHROOM_POT = register("maceta_mistica", new BlockItem(ModBlocks.MUSHROOM_POT, new Item.Settings()));
    public static final Item CIGARETTE_TABLE = register("mesa_de_cigarrillos", new BlockItem(ModBlocks.CIGARETTE_TABLE, new Item.Settings()));
    public static final Item MIXING_TABLE = register("mesa_de_mezclas", new BlockItem(ModBlocks.MIXING_TABLE, new Item.Settings()));

    private ModItems() { }

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(FiccionMod.MOD_ID, name), item);
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(entries -> {
            entries.add(VAPE_WATERMELON);
            entries.add(VAPE_BERRY);
            entries.add(VAPE_LEMON);
            entries.add(MAGIC_MUSHROOM);
            entries.add(MUSHROOM_JOINT);
            entries.add(STIMULANT_POWDER);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> {
            entries.add(MUSHROOM_SEEDS);
            entries.add(NARCOTIC_BERRIES);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(MIXING_POWDER);
            entries.add(VAPE_REFILL);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(MUSHROOM_POT);
            entries.add(CIGARETTE_TABLE);
            entries.add(MIXING_TABLE);
        });
        TradeOfferHelper.registerWanderingTraderOffers(1, factories -> {
            factories.add((trader, random) -> new TradeOffer(new ItemStack(Items.EMERALD, 4),
                    new ItemStack(NARCOTIC_BERRIES, 3), 4, 5, 0.05f));
            factories.add((trader, random) -> new TradeOffer(new ItemStack(Items.EMERALD, 2),
                    new ItemStack(MUSHROOM_SEEDS, 1), 5, 3, 0.05f));
            factories.add((trader, random) -> new TradeOffer(new ItemStack(Items.EMERALD, 3),
                    new ItemStack(MIXING_POWDER, 2), 4, 4, 0.05f));
            factories.add((trader, random) -> new TradeOffer(new ItemStack(Items.EMERALD, 3),
                    new ItemStack(VAPE_REFILL, 1), 6, 4, 0.05f));
        });
        TradeOfferHelper.registerWanderingTraderOffers(2, factories -> {
            factories.add((trader, random) -> new TradeOffer(new ItemStack(Items.EMERALD, 5),
                    new ItemStack(VAPE_WATERMELON, 1), 4, 5, 0.05f));
            factories.add((trader, random) -> new TradeOffer(new ItemStack(Items.EMERALD, 5),
                    new ItemStack(VAPE_BERRY, 1), 4, 5, 0.05f));
            factories.add((trader, random) -> new TradeOffer(new ItemStack(Items.EMERALD, 5),
                    new ItemStack(VAPE_LEMON, 1), 4, 5, 0.05f));
        });
        FiccionMod.LOGGER.info("Registrando items de Ficción");
    }
}
