package com.noshricardo.immersivefirefights.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;

public class GunSteamParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private float initialHeat;
    private float rise;


    public GunSteamParticle(ClientLevel level, double x, double y, double z,
                            SpriteSet spriteSet, double xSpeed, double ySpeed, double zSpeed, float initialHeat) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.sprites = spriteSet;
        this.pickSprite(this.sprites);
        this.initialHeat = Math.clamp(initialHeat, 0.0F, 1.0F);
        this.setAlpha(0.8F);
        this.quadSize = 0.05F * this.random.nextFloat();
        this.setColor(0.5f, 0.5f, 0.5f);
        this.rise = 0.0002f;
        this.setParticleSpeed(0.0D, 0.0D, 0.0D);

        // Physics adjustments for smoke
        this.friction = 0.0F;
        //this.yd += 0.004D; // Slight upward drift
        this.lifetime = 60 + this.random.nextInt(20);
    }

    public void setInitialHeat(float heat){
        this.initialHeat = heat;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {


            this.setSpriteFromAge(this.sprites);
            this.setParticleSpeed(this.xd, this.yd + rise, this.zd);

            // Example: Transition from light grey to glowing bright yellow over its lifetime
            float progress = (float) this.age / (float) this.lifetime;
            updateColorAndAlpha(progress);
        }
    }

    public void setHeat(float heat){
        this.initialHeat = Math.clamp(heat, 0.0f, 1.0f);
    }

    private void updateColorAndAlpha(float progress) {
        // Effective heat starts at initialHeat and cools down to 0.0 (grey smoke) over lifetime
        float currentHeat = this.initialHeat * (1.0F - progress);
    }

    public void setAlphaExternal (float a){
        this.setAlpha(a);
    }

    public void setRise(float rise){
        this.rise = rise;
    }

    @Override
    public int getLightColor(float partialTick) {
        // Force maximum block and sky light (15, 15) so the smoke glows
        // regardless of whether the player is standing in the dark or a bright field.
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
