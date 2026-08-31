package com.noshricardo.immersivefirefights.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;

public class GunSparkParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    private float initialHeat;
    private float rise;


    public GunSparkParticle(ClientLevel level, double x, double y, double z,
                            SpriteSet spriteSet, double xSpeed, double ySpeed, double zSpeed, float initialHeat) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        this.sprites = spriteSet;
        this.pickSprite(this.sprites);
        this.initialHeat = Math.clamp(initialHeat, 0.0F, 1.0F);
        this.setAlpha(0.8F);
        this.quadSize = 0.1f + 0.4F * this.random.nextFloat();
        this.setColor(0.5f, 0.5f, 0.5f);
        this.rise = -0.005f;
        //float red = 0.0F + (initialHeat * 0.8F);
        //float green = 0.0F + (initialHeat * 0.7F);
        //float blue = 0.0F + (initialHeat * 0.5F);
        //this.setColor(red, green, blue);



        // Physics adjustments for smoke
        this.friction = 0.0F;
        //this.yd += 0.004D; // Slight upward drift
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

        if (true) {
            // Glowing phase: transitions from bright yellow/white down to warm orange-grey
            //float red = 1F + (progress * -0.2f);   // 1.0 to 1.8
            //float green = 0.6F + (progress * -0.5f); // 0.9 to 1.8
            //float blue = 0.1F + (progress * -0.1f);  // Lower blue when hot, rising slightly as it cools
            float red = currentHeat;   //
            float green = 0.7F * (currentHeat/1.25f);
            float blue = 0.1F * currentHeat;
            this.setColor(red, green, blue);


            //this.setAlpha(0.6F);
        //} else {
        //    // Cooled down phase: regular light grey smoke fading out
        //    float coolProgress = (progress - (this.initialHeat * 0.5F)) / (1.0F - (this.initialHeat * 0.5F));
        //    coolProgress = Math.clamp(coolProgress, 0.0F, 1.0F);
        //
        //    float grey = 0.8F - (coolProgress * 0.1F); // Dims slightly as it dissipates
        //    this.setColor(grey, grey, grey);
        //    this.setAlpha(0.4F * (1.0F - coolProgress));
        }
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
        // PARTICLE_SHEET_TRANSLUCENT works well,
        // or ensure your texture itself uses additive properties if using a custom shader.
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
