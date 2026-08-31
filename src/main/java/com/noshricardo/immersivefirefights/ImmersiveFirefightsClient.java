package com.noshricardo.immersivefirefights;

import com.noshricardo.immersivefirefights.light.MuzzleFlashLight;
import com.noshricardo.immersivefirefights.particle.GunSmokeParticle;
import com.noshricardo.immersivefirefights.particle.GunSparkParticle;
import com.noshricardo.immersivefirefights.particle.GunSteamParticle;
import com.noshricardo.immersivefirefights.particle.ModParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.LinkedList;
import java.util.List;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = ImmersiveFirefights.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = ImmersiveFirefights.MODID, value = Dist.CLIENT)
public class ImmersiveFirefightsClient {

    public static List<MuzzleFlashLight> flashes = new LinkedList<>();

    public ImmersiveFirefightsClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        ImmersiveFirefights.LOGGER.info("HELLO FROM CLIENT SETUP");
        ImmersiveFirefights.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticleTypes.GUN_SMOKE.get(), spriteSet -> (type, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            // Default initial heat to 1.0F if spawned via standard commands/packets
            return new GunSmokeParticle(level, x, y, z, spriteSet, xSpeed, ySpeed, zSpeed, 1.0F);
        });
        event.registerSpriteSet(ModParticleTypes.GUN_SPARK.get(), spriteSet -> (type, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            // Default initial heat to 1.0F if spawned via standard commands/packets
            return new GunSparkParticle(level, x, y, z, spriteSet, xSpeed, ySpeed, zSpeed, 1.0F);
        });
        event.registerSpriteSet(ModParticleTypes.GUN_STEAM.get(), spriteSet -> (type, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
            // Default initial heat to 1.0F if spawned via standard commands/packets
            return new GunSteamParticle(level, x, y, z, spriteSet, xSpeed, ySpeed, zSpeed, 1.0F);
        });
    }


}
