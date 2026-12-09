package com.luckmod;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.List;

public class DoorHouse {
    private record Pending(ServerWorld world, ServerPlayerEntity player, BlockPos pos) {}

    private static final List<Pending> PENDING = new ArrayList<>();

    public static void register() {
        // Запоминаем, куда игрок пытается поставить дверь
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (world.isClient || !(player instanceof ServerPlayerEntity sp)) return ActionResult.PASS;
            ItemStack stack = player.getStackInHand(hand);
            if (!(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof DoorBlock)) return ActionResult.PASS;
            ItemPlacementContext ctx = new ItemPlacementContext(player, hand, stack, hit);
            PENDING.add(new Pending((ServerWorld) world, sp, ctx.getBlockPos().toImmutable()));
            return ActionResult.PASS;
        });

        // В конце тика проверяем, что дверь реально встала
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (PENDING.isEmpty()) return;
            List<Pending> copy = new ArrayList<>(PENDING);
            PENDING.clear();
            for (Pending p : copy) handle(p);
        });
    }

    private static void handle(Pending p) {
        ServerWorld w = p.world();
        BlockPos pos = p.pos();
        BlockState door = w.getBlockState(pos);
        if (!(door.getBlock() instanceof DoorBlock) || door.get(DoorBlock.HALF) != DoubleBlockHalf.LOWER) return;
        if (w.random.nextDouble() >= LuckMod.HOUSE_CHANCE) return;

        Direction inward = door.get(DoorBlock.FACING); // дом уходит вперёд от игрока
        Direction right = inward.rotateYClockwise();
        Random rnd = w.random;
        boolean collapse = rnd.nextDouble() < LuckMod.HOUSE_COLLAPSE_CHANCE;

        BlockState planks = Blocks.OAK_PLANKS.getDefaultState();
        BlockState cobble = Blocks.COBBLESTONE.getDefaultState();
        BlockState glass = Blocks.GLASS.getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();

        for (int wd = -2; wd <= 2; wd++) {
            for (int d = 0; d <= 4; d++) {
                for (int h = -1; h <= 3; h++) {
                    if (d == 0 && wd == 0 && (h == 0 || h == 1)) continue; // место двери
                    BlockPos bp = pos.offset(right, wd).offset(inward, d).up(h);

                    boolean edge = Math.abs(wd) == 2 || d == 0 || d == 4;
                    boolean window = h == 1 && ((Math.abs(wd) == 2 && d == 2) || (d == 4 && wd == 0));

                    BlockState s;
                    boolean breakable = true;
                    if (h == -1) { s = planks; breakable = false; }
                    else if (h == 3) s = planks;
                    else if (edge) s = window ? glass : cobble;
                    else if (h == 0 && wd == 1 && d == 3) s = Blocks.TORCH.getDefaultState();
                    else s = air;

                    if (collapse && breakable && s != air && rnd.nextDouble() < 0.6) s = air;

                    BlockState old = w.getBlockState(bp);
                    if (old.getHardness(w, bp) < 0 || old.hasBlockEntity()) continue;
                    w.setBlockState(bp, s, Block.NOTIFY_ALL);
                }
            }
        }

        p.player().sendMessage(Text.literal(collapse ? "Дом построился, но рухнул!" : "Появился дом!"), true);
    }
}
