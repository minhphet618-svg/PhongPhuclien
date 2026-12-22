package com.minhphet618.phongphu.modules;

import com.minhphet618.phongphu.PhongPhuAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.Chunk;

import java.util.ArrayList;
import java.util.List;

public class BaseFinder extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();
    private final SettingGroup sgRender = settings.createGroup("Render");

    private final Setting<Integer> scanInterval = sgGeneral.add(new IntSetting.Builder()
        .name("scan-interval")
        .description("Ticks between analyses of chunks already loaded by the client.")
        .defaultValue(100)
        .range(20, 1200)
        .sliderRange(20, 400)
        .build()
    );

    private final Setting<Integer> maxHeightVariation = sgGeneral.add(new IntSetting.Builder()
        .name("max-height-variation")
        .description("Maximum surface height difference for a recommended base area.")
        .defaultValue(8)
        .range(1, 64)
        .sliderRange(1, 24)
        .build()
    );

    private final Setting<Integer> waterCoverLimit = sgGeneral.add(new IntSetting.Builder()
        .name("water-cover-limit")
        .description("Chunks at or above this percentage of water-covered surface are marked avoid.")
        .defaultValue(30)
        .range(1, 100)
        .sliderRange(1, 100)
        .build()
    );

    private final Setting<Integer> renderDistance = sgRender.add(new IntSetting.Builder()
        .name("render-distance")
        .description("Maximum distance from the player, in chunks, to render analyzed areas.")
        .defaultValue(8)
        .range(1, 32)
        .sliderRange(1, 16)
        .build()
    );

    private final Setting<SettingColor> recommendedColor = sgRender.add(new ColorSetting.Builder()
        .name("recommended-color")
        .description("Color used for relatively flat, mostly dry terrain.")
        .defaultValue(new SettingColor(74, 160, 112, 45))
        .build()
    );

    private final Setting<SettingColor> avoidColor = sgRender.add(new ColorSetting.Builder()
        .name("avoid-color")
        .description("Color used for uneven or water-covered terrain.")
        .defaultValue(new SettingColor(190, 75, 85, 45))
        .build()
    );

    private final List<TerrainMarker> markers = new ArrayList<>();
    private ClientWorld scannedWorld;
    private int ticksUntilScan;

    public BaseFinder() {
        super(PhongPhuAddon.CATEGORY, "base-finder", "Highlights terrain suggestions from client-loaded chunks only.");
    }

    @Override
    public void onActivate() {
        markers.clear();
        scannedWorld = null;
        ticksUntilScan = 0;
    }

    @Override
    public void onDeactivate() {
        markers.clear();
        scannedWorld = null;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.world == null || mc.player == null) {
            markers.clear();
            scannedWorld = null;
            return;
        }

        if (mc.world != scannedWorld) {
            markers.clear();
            scannedWorld = mc.world;
            ticksUntilScan = 0;
        }

        if (ticksUntilScan > 0) {
            ticksUntilScan--;
            return;
        }

        scanLoadedChunks();
        ticksUntilScan = scanInterval.get();
    }

    private void scanLoadedChunks() {
        markers.clear();
        BlockPos.Mutable blockPos = new BlockPos.Mutable();
        int bottomY = mc.world.getBottomY();

        for (Chunk chunk : Utils.chunks()) {
            Heightmap surface = chunk.getHeightmap(Heightmap.Type.WORLD_SURFACE);
            int minHeight = Integer.MAX_VALUE;
            int maxHeight = Integer.MIN_VALUE;
            int totalHeight = 0;
            int waterColumns = 0;

            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int height = surface.get(x, z);
                    minHeight = Math.min(minHeight, height);
                    maxHeight = Math.max(maxHeight, height);
                    totalHeight += height;

                    if (height > bottomY) {
                        blockPos.set(chunk.getPos().getStartX() + x, height - 1, chunk.getPos().getStartZ() + z);
                        BlockState topBlock = chunk.getBlockState(blockPos);
                        if (!topBlock.getFluidState().isEmpty()) waterColumns++;
                    }
                }
            }

            int heightVariation = maxHeight - minHeight;
            int waterPercent = waterColumns * 100 / 256;
            boolean avoid = maxHeight <= bottomY
                || heightVariation > maxHeightVariation.get()
                || waterPercent >= waterCoverLimit.get();

            markers.add(new TerrainMarker(
                chunk.getPos().x,
                chunk.getPos().z,
                totalHeight / 256,
                avoid
            ));
        }
    }

    @EventHandler
    private void onRender3D(Render3DEvent event) {
        if (mc.player == null || mc.world == null) return;

        int playerChunkX = mc.player.getChunkPos().x;
        int playerChunkZ = mc.player.getChunkPos().z;
        int distance = renderDistance.get();

        for (TerrainMarker marker : markers) {
            if (Math.abs(marker.chunkX() - playerChunkX) > distance
                || Math.abs(marker.chunkZ() - playerChunkZ) > distance
                || !mc.world.getChunkManager().isChunkLoaded(marker.chunkX(), marker.chunkZ())) continue;

            SettingColor color = marker.avoid() ? avoidColor.get() : recommendedColor.get();
            double minX = marker.chunkX() * 16.0;
            double minZ = marker.chunkZ() * 16.0;
            double minY = marker.surfaceY() - 0.1;
            double maxY = marker.surfaceY() + 0.1;

            event.renderer.box(
                minX, minY, minZ,
                minX + 16, maxY, minZ + 16,
                color, color, ShapeMode.Both, 0
            );
        }
    }

    private record TerrainMarker(int chunkX, int chunkZ, int surfaceY, boolean avoid) {
    }
}
