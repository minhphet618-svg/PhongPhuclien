package com.minhphet618.phongphu.modules;

import com.minhphet618.phongphu.PhongPhuAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public class TuNapAnchor extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgSafety = settings.createGroup("An toàn");

    private final Setting<Boolean> autoTrigger = sgGeneral.add(new BoolSetting.Builder()
        .name("tu-dong-kich-hoat")
        .description("Tự xử lý Anchor khi có người chơi khác vào phạm vi.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> triggerRange = sgGeneral.add(new DoubleSetting.Builder()
        .name("pham-vi-phat-hien")
        .description("Khoảng cách phát hiện người chơi quanh Anchor.")
        .defaultValue(16.0)
        .min(2.0)
        .sliderMax(64.0)
        .build()
    );

    private final Setting<Integer> actionDelay = sgGeneral.add(new IntSetting.Builder()
        .name("do-tre-thao-tac")
        .description("Số tick nghỉ giữa các lần tương tác; 1 tick là nhanh nhất.")
        .defaultValue(1)
        .min(1)
        .sliderMax(10)
        .build()
    );

    private final Setting<Boolean> safetyCheck = sgSafety.add(new BoolSetting.Builder()
        .name("tranh-tu-no")
        .description("Không kích nổ nếu bản thân đứng quá gần Anchor.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Double> safeDistance = sgSafety.add(new DoubleSetting.Builder()
        .name("khoang-cach-an-toan")
        .description("Khoảng cách tối thiểu của bạn tới Anchor trước khi kích nổ.")
        .defaultValue(6.0)
        .min(1.0)
        .sliderMax(12.0)
        .visible(safetyCheck::get)
        .build()
    );

    private long lastActionTick = Long.MIN_VALUE;

    public TuNapAnchor() {
        super(PhongPhuAddon.CATEGORY, "tu-nap-anchor",
            "Tự nạp và kích nổ Respawn Anchor khi có người chơi đến gần.");
    }

    @Override
    public void onActivate() {
        lastActionTick = Long.MIN_VALUE;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.world == null || mc.interactionManager == null) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult blockHit)) return;

        BlockState state = mc.world.getBlockState(blockHit.getBlockPos());
        if (!(state.getBlock() instanceof RespawnAnchorBlock)) return;
        if (autoTrigger.get() && !hasNearbyPlayer(blockHit)) return;

        boolean fullyCharged = state.get(RespawnAnchorBlock.CHARGES) >= 4;
        boolean inExplosiveDimension = !mc.world.getRegistryKey().equals(World.NETHER);
        double selfDistance = Math.sqrt(mc.player.squaredDistanceTo(blockHit.getBlockPos().toCenterPos()));

        if (fullyCharged && inExplosiveDimension && safetyCheck.get()
            && selfDistance < safeDistance.get()) return;

        long now = mc.world.getTime();
        if (lastActionTick != Long.MIN_VALUE && now - lastActionTick < actionDelay.get()) return;

        if (fullyCharged) {
            if (inExplosiveDimension) {
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHit);
                lastActionTick = now;
            }
            return;
        }

        int glowstoneSlot = findGlowstone();
        if (glowstoneSlot == -1) return;

        int previousSlot = mc.player.getInventory().getSelectedSlot();
        mc.player.getInventory().setSelectedSlot(glowstoneSlot);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHit);
        mc.player.getInventory().setSelectedSlot(previousSlot);
        lastActionTick = now;
    }

    private boolean hasNearbyPlayer(BlockHitResult blockHit) {
        double rangeSquared = triggerRange.get() * triggerRange.get();
        var anchorPos = blockHit.getBlockPos().toCenterPos();

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isSpectator() || !player.isAlive()) continue;
            if (player.squaredDistanceTo(anchorPos) <= rangeSquared) return true;
        }
        return false;
    }

    private int findGlowstone() {
        for (int slot = 0; slot < 9; slot++) {
            if (mc.player.getInventory().getStack(slot).isOf(Items.GLOWSTONE)) return slot;
        }
        return -1;
    }
}
