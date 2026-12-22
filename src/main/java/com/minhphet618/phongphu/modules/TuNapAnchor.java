package com.minhphet618.phongphu.modules;

import com.minhphet618.phongphu.PhongPhuAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class TuNapAnchor extends Module {
    private int cooldown;

    public TuNapAnchor() {
        super(PhongPhuAddon.CATEGORY, "tu-nap-anchor", "Tự dùng Glowstone để nạp Respawn Anchor đang ngắm. Không tự đặt hoặc kích nổ Anchor.");
    }

    @Override
    public void onActivate() {
        cooldown = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        HitResult target = mc.crosshairTarget;
        if (!(target instanceof BlockHitResult blockHit)) return;

        BlockState state = mc.world.getBlockState(blockHit.getBlockPos());
        if (!(state.getBlock() instanceof RespawnAnchorBlock)) return;
        if (state.get(RespawnAnchorBlock.CHARGES) >= 4) return;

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
        cooldown = 8;
    }
}
