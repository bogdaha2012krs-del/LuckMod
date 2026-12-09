package com.luckmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public class LuckMod implements ModInitializer {
    public static final String MOD_ID = "luckmod";

    // ===== НАСТРОЙКИ (меняй тут) =====
    public static final double MINING_BONUS_CHANCE = 0.25;   // шанс множителя при ломании блока
    public static final double HOUSE_CHANCE = 0.30;          // шанс дома при установке двери
    public static final double HOUSE_COLLAPSE_CHANCE = 0.50; // шанс, что дом рухнет
    public static final int MULT_MIN = 10;
    public static final int MULT_MAX = 100;
    // =================================

    public static final Item UPGRADER = new UpgraderItem(new FabricItemSettings().maxCount(16));

    public static int randomMultiplier(Random random) {
        return random.nextBetween(MULT_MIN, MULT_MAX);
    }

    @Override
    public void onInitialize() {
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, "upgrader"), UPGRADER);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> e.add(UPGRADER));
        MiningBonus.register();
        DoorHouse.register();
    }
}
