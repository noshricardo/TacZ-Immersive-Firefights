package com.noshricardo.immersivefirefights.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import org.jspecify.annotations.NonNull;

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
        this.quadSize = 0.125F * this.random.nextFloat();
        this.setColor(0.5f, 0.5f, 0.5f);
        this.rise = 0.01f;
        this.setPower(0.5f);
        //this.setParticleSpeed(this.xd + (random.nextFloat() - 0.5) * 0.000125, this.yd + rise, this.zd + (random.nextFloat() - 0.5) * 0.000125);


        // Physics adjustments for smoke
        this.friction = 0F;
        //this.yd += 0.004D; // Slight upward drift
        this.lifetime = 10 + this.random.nextInt(2);
    }

    public void setInitialHeat(float heat){
        this.initialHeat = heat;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.removed) {
            this.setSpriteFromAge(this.sprites);
            //this.setParticleSpeed(this.xd, this.yd + rise, this.zd);
        }
    }

    @Override
    public @NonNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
