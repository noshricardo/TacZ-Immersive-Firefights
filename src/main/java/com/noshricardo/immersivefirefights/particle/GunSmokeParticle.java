package com.noshricardo.immersivefirefights.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class GunSmokeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private float initialHeat;

    public GunSmokeParticle(ClientLevel level, double x, double y, double z,
                            SpriteSet spriteSet, double xSpeed, double ySpeed, double zSpeed, float initialHeat) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.sprites = spriteSet;
        this.initialHeat = Math.clamp(initialHeat, 0.0F, 1.0F);



        // Physics adjustments for smoke
        this.friction = 0.96F;
        this.yd += 0.004D; // Slight upward drift
        this.lifetime = 30 + this.random.nextInt(20);
    }

    public void setInitialHeat(float heat){
        this.initialHeat = heat;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {
            this.setSpriteFromAge(this.sprites);

            // Example: Transition from light grey to glowing bright yellow over its lifetime
            float progress = (float) this.age / (float) this.lifetime;
            updateColorAndAlpha(progress);
        }
    }

    private void updateColorAndAlpha(float progress) {
        // Effective heat starts at initialHeat and cools down to 0.0 (grey smoke) over lifetime
        float currentHeat = this.initialHeat * (1.0F - progress);

        if (currentHeat > 0.05F) {
            // Glowing phase: transitions from bright yellow/white down to warm orange-grey
            float red = 1.0F + (currentHeat * 0.8F);   // 1.0 to 1.8
            float green = 0.9F + (currentHeat * 0.9F); // 0.9 to 1.8
            float blue = 0.2F + (currentHeat * 0.5F);  // Lower blue when hot, rising slightly as it cools

            this.setColor(red, green, blue);
            this.setAlpha(0.8F);
        } else {
            // Cooled down phase: regular light grey smoke fading out
            float coolProgress = (progress - (this.initialHeat * 0.5F)) / (1.0F - (this.initialHeat * 0.5F));
            coolProgress = Math.clamp(coolProgress, 0.0F, 1.0F);

            float grey = 0.8F - (coolProgress * 0.1F); // Dims slightly as it dissipates
            this.setColor(grey, grey, grey);
            this.setAlpha(0.7F * (1.0F - coolProgress));
        }
    }

    @Override
    public int getLightColor(float partialTick) {
        // Force maximum block and sky light (15, 15) so the smoke glows
        // regardless of whether the player is standing in the dark or a bright field.
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        // PARTICLE_SHEET_TRANSLUCENT works well,
        // or ensure your texture itself uses additive properties if using a custom shader.
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    protected float getU0() {
        return 0;
    }

    @Override
    protected float getU1() {
        return 0;
    }

    @Override
    protected float getV0() {
        return 0;
    }

    @Override
    protected float getV1() {
        return 0;
    }
}