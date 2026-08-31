package com.noshricardo.immersivefirefights.light;

import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public class MuzzleFlashLight implements DynamicLightBehavior {
    private final double x;
    private final double y;
    private final double z;
    private final BoundingBox box;
    private int remainingTicks = 600;
    private int lastLuminance = 15;
    private int luminance = 15;

    public MuzzleFlashLight(BlockPos pos) {
        this.x = pos.getX() + 0.5;
        this.y = pos.getY() + 0.5;
        this.z = pos.getZ() + 0.5;

        this.box = new BoundingBox(
                pos.getX(), pos.getX() + 1,
                pos.getY(), pos.getY() + 1,
                pos.getZ(), pos.getZ() + 1
        );
    }

    @Override
    public @Range(from = 0, to = 15) double lightAtPos(BlockPos pos, double falloffRatio) {
        double dx = pos.getX() - this.x + 0.5;
        double dy = pos.getY() - this.y + 0.5;
        double dz = pos.getZ() - this.z + 0.5;

        double distanceSquared = dx * dx + dy * dy + dz * dz;
        return Math.max(
                this.luminance - Math.sqrt(distanceSquared) * falloffRatio,
                0.0
        );
    }

    @Override
    public @NotNull BoundingBox getBoundingBox() {
        return this.box;
    }

    @Override
    public boolean hasChanged() {
        if (this.luminance != this.lastLuminance) {
            this.lastLuminance = this.luminance;
            return true;
        } else {
            return false;
        }
    }

    public void tick() {
        // Function called every tick somewhere.
        this.luminance = (int) (remainingTicks / 600.f * 15.f);
        this.remainingTicks--;
    }

    @Override
    public boolean isRemoved() {
        return this.remainingTicks == 0;
    }
}
