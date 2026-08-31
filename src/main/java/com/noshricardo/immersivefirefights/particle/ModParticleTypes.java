package com.noshricardo.immersivefirefights.particle;

import com.noshricardo.immersivefirefights.ImmersiveFirefights;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticleTypes {

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, ImmersiveFirefights.MODID);

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GUN_SMOKE =
            PARTICLE_TYPES.register("gun_smoke", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GUN_SPARK =
            PARTICLE_TYPES.register("gun_spark", () -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GUN_STEAM =
            PARTICLE_TYPES.register("gun_steam", () -> new SimpleParticleType(false));



}
