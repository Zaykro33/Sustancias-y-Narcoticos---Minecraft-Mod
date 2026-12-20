package es.quiros.ficcion;

import es.quiros.ficcion.item.ModItems;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.util.Identifier;

import java.util.Set;

public final class DrugcraftLoot {
    private static final Set<Identifier> FARMER_HOUSES = Set.of(
            new Identifier("minecraft", "chests/village/village_plains_house"),
            new Identifier("minecraft", "chests/village/village_desert_house"),
            new Identifier("minecraft", "chests/village/village_savanna_house"),
            new Identifier("minecraft", "chests/village/village_taiga_house"),
            new Identifier("minecraft", "chests/village/village_snowy_house"));

    private DrugcraftLoot() { }

    public static void register() {
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, table, source) -> {
            if (!FARMER_HOUSES.contains(id)) return;
            table.pool(LootPool.builder()
                    .rolls(ConstantLootNumberProvider.create(1.0f))
                    .conditionally(RandomChanceLootCondition.builder(0.18f))
                    .with(ItemEntry.builder(ModItems.MUSHROOM_SEEDS).weight(3))
                    .with(ItemEntry.builder(ModItems.STIMULANT_POWDER).weight(1))
                    .with(ItemEntry.builder(ModItems.MIXING_POWDER).weight(2))
                    .with(ItemEntry.builder(DrugcraftContent.STRAWBERRY_SEEDS).weight(2))
                    .with(ItemEntry.builder(DrugcraftContent.HOT_PEPPER_SEEDS).weight(1))
                    .with(ItemEntry.builder(DrugcraftContent.BROCCOLI_SEEDS).weight(1))
                    .with(ItemEntry.builder(DrugcraftContent.LETTUCE_SEEDS).weight(2))
                    .with(ItemEntry.builder(DrugcraftContent.LEMON_SEEDS).weight(1))
                    .with(ItemEntry.builder(DrugcraftContent.BANANA_SEEDS).weight(1))
                    .with(ItemEntry.builder(DrugcraftContent.DRAGONFRUIT_SEEDS).weight(1)));
        });
    }
}
