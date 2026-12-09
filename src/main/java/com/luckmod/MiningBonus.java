package com.luckmod;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.List;

public class MiningBonus {
    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (!(world instanceof ServerWorld sw) || player.isCreative()) return;
            if (sw.random.nextDouble() >= LuckMod.MINING_BONUS_CHANCE) return;

            int mult = LuckMod.randomMultiplier(sw.random);
            List<ItemStack> drops = Block.getDroppedStacks(state, sw, pos, be, player, player.getMainHandStack());
            for (ItemStack s : drops) {
                int extra = s.getCount() * (mult - 1);
                while (extra > 0) {
                    int n = Math.min(extra, s.getMaxCount());
                    ItemStack c = s.copy();
                    c.setCount(n);
                    Block.dropStack(sw, pos, c);
                    extra -= n;
                }
            }
            player.sendMessage(Text.literal("Дроп x" + mult + "!"), true);
        });
    }
}
