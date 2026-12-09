package com.luckmod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class UpgraderItem extends Item {
    public UpgraderItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack self = user.getStackInHand(hand);
        Hand otherHand = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        ItemStack target = user.getStackInHand(otherHand);

        if (target.isEmpty() || target.isOf(this)) {
            if (!world.isClient) user.sendMessage(Text.literal("Возьми предмет в другую руку"), true);
            return TypedActionResult.fail(self);
        }

        if (!world.isClient) {
            int mult = LuckMod.randomMultiplier(world.random);
            int total = target.getCount() * mult;
            ItemStack base = target.copy();
            user.setStackInHand(otherHand, ItemStack.EMPTY);
            while (total > 0) {
                int n = Math.min(total, base.getMaxCount());
                ItemStack c = base.copy();
                c.setCount(n);
                user.getInventory().offerOrDrop(c);
                total -= n;
            }
            if (!user.getAbilities().creativeMode) self.decrement(1);
            user.sendMessage(Text.literal("Апгрейд x" + mult + "!"), true);
        }
        return TypedActionResult.success(self, world.isClient());
    }
}
