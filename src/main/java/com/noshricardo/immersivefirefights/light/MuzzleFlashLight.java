package com.noshricardo.immersivefirefights.light;

import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public class MuzzleFlashLight implements DynamicLightBehavior {
    private final double x;
    private final double y;
    private final double z;
    private final BoundingBox box;
    private int remainingTicks = 1;
    private int lastLuminance = 15;
    private int luminance = 15;

    public MuzzleFlashLight(Vec3 pos) {
        this.x = pos.x;
        this.y = pos.y;
        this.z = pos.z;

        this.box = new BoundingBox(
                (int)pos.x - 4, (int)pos.x + 4,
                (int)pos.y - 4, (int)pos.y + 4,
                (int)pos.z - 4, (int)pos.z + 4
        );
    }

    @Override
    public @Range(from = 0, to = 15) double lightAtPos(BlockPos pos, double falloffRatio) {
        double dx = pos.getX() - this.x + 0.5;
        double dy = pos.getY() - this.y + 0.5;
        double dz = pos.getZ() - this.z + 0.5;

        double distanceSquared = dx * dx + dy * dy + dz * dz;
        return Math.max(
                this.luminance - Math.sqrt(distanceSquared) * falloffRatio/1.5,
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
            return true;
        }
    }

    public void tick() {
        // Function called every tick somewhere.
        //this.luminance = (int) (remainingTicks / 12.f * 15.f);
        this.remainingTicks--;
    }

    @Override
    public boolean isRemoved() {
        return this.remainingTicks == 0;
    }
}
