package com.minhphet618.phongphu.modules;

import com.minhphet618.phongphu.PhongPhuAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class TuNapAnchor extends Module {
    private static final double TRIGGER_RANGE_SQUARED = 25.0;

    public TuNapAnchor() {
        super(PhongPhuAddon.CATEGORY, "tu-nap-anchor",
            "Đặt Anchor thủ công. Khi người chơi khác đến gần 5 block, tự nạp Glowstone thật nhanh và kích nổ.");
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;

        HitResult target = mc.crosshairTarget;
        if (!(target instanceof BlockHitResult blockHit)) return;

        BlockState state = mc.world.getBlockState(blockHit.getBlockPos());
        if (!(state.getBlock() instanceof RespawnAnchorBlock)) return;

        // Chỉ kích hoạt khi có người chơi khác đứng gần Anchor.
        boolean nearbyPlayer = false;
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isSpectator()) continue;
            if (player.squaredDistanceTo(blockHit.getBlockPos().toCenterPos()) <= TRIGGER_RANGE_SQUARED) {
                nearbyPlayer = true;
                break;
            }
        }
        if (!nearbyPlayer) return;

        // Respawn Anchor không thể phát nổ ở chiều mà Anchor hoạt động.
        if (state.get(RespawnAnchorBlock.CHARGES) >= 4) {
            if (!mc.world.getDimension().respawnAnchorWorks()) {
                useGlowstoneOnAnchor(blockHit);
            }
            return;
        }

        useGlowstoneOnAnchor(blockHit);
    }

    private void useGlowstoneOnAnchor(BlockHitResult blockHit) {
        int glowstoneSlot = -1;
        for (int slot = 0; slot < 9; slot++) {
            if (mc.player.getInventory().getStack(slot).isOf(Items.GLOWSTONE)) {
                glowstoneSlot = slot;
                break;
            }
        }
        if (glowstoneSlot == -1) return;

        int previousSlot = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(glowstoneSlot);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHit);
        mc.player.getInventory().setSelectedSlot(previousSlot);
    }
}
