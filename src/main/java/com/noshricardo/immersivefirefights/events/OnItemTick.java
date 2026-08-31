package com.noshricardo.immersivefirefights.events;


import com.google.common.eventbus.Subscribe;
import com.noshricardo.immersivefirefights.ImmersiveFirefights;
import com.noshricardo.immersivefirefights.ImmersiveFirefightsClient;
import com.noshricardo.immersivefirefights.light.DynamicLightInitializer;
import com.noshricardo.immersivefirefights.light.MuzzleFlashLight;
import com.noshricardo.immersivefirefights.particle.ModParticleTypes;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = ImmersiveFirefights.MODID)
public class OnItemTick {

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event){
        if(event.getEntity().level() instanceof ClientLevel) {
            if(!ImmersiveFirefightsClient.flashes.isEmpty()) {
                java.util.Iterator<MuzzleFlashLight> iterator = ImmersiveFirefightsClient.flashes.iterator();
                while (iterator.hasNext()) {
                    MuzzleFlashLight f = iterator.next();
                    f.tick();

                    if (f.isRemoved()) {
                        iterator.remove();
                    }
                }
            }
        }
        ItemStack stack = event.getEntity().getMainHandItem();
        if(event.getEntity().tickCount % 10 == 0){
            if(!stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).equals(CustomData.EMPTY)){
                if(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                        .getUnsafe()
                        .getInt("heat") > 0){
                    stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, customData -> {
                                return customData.update(tag -> {
                                    int heat = tag.getInt("heat");

                                    if (!tag.contains("heat")) {

                                    } else {
                                        if (heat > 0 ) {
                                            if (heat - ((heat/100f) * 8) <= 0){
                                                tag.putInt("heat", 0);
                                            } else {
                                                tag.putInt("heat", (int)(heat - ((heat/100f) * 8)));
                                            }
                                            if(heat >= 30) {
                                                Player entity = event.getEntity();
                                                IGun gun = IGun.getIGunOrNull(stack);
                                                assert gun != null;
                                                ResourceLocation gunID = gun.getGunId(stack);
                                                Vec3 lookAngle = entity.getLookAngle();
                                                double yaw = Math.toRadians(entity.getYRot());
                                                Vec3 pos = entity.getEyePosition(0);//.add(lookAngle.scale(8));
                                                //float heat = gun.getHeatAmount(stack);

                                                Vec3 vel = lookAngle.scale(0.5);//.add(0 ,0.5, 0);


                                                // 1. Get the entity's eye position and look direction (handles yaw and pitch automatically)
                                                Vec3 eyePos = entity.getEyePosition(0);
                                                Vec3 forward = entity.getLookAngle(); // Normalized forward vector

                                                // 2. Compute the Right and Up vectors relative to the view direction
                                                Vec3 worldUp = new Vec3(0, 1, 0);
                                                Vec3 right = forward.cross(worldUp);
                                                if (right.lengthSqr() < 1.0E-7) {
                                                    // Fallback if looking straight up or down
                                                    right = new Vec3(1, 0, 0);
                                                } else {
                                                    right = right.normalize();
                                                }
                                                Vec3 up = right.cross(forward).normalize();


                                                var clientIndexOpt = TimelessAPI.getClientGunIndex(gunID);
                                                if (clientIndexOpt.isPresent()) {
                                                    var clientIndex = clientIndexOpt.get();
                                                    BedrockPart muzzle = clientIndex.getDefaultDisplay().getGunModel().getMuzzleFlashPosPath().getFirst();
                                                    //clientIndex.getGunData().getHeatData().
                                                    Vec3 muzzlePos = new Vec3(
                                                            muzzle.y + Math.sin(-yaw) + muzzle.x * Math.cos(-yaw),
                                                            muzzle.z,
                                                            muzzle.y * Math.cos(-yaw) + muzzle.x * Math.sin(-yaw)
                                                    ).scale(0.03);
                                                    muzzlePos = right.scale(muzzle.x).add(up.scale(muzzle.z - 0)).add(forward.scale(muzzle.y - 8)).scale(0.04);
                                                    pos = pos.add(muzzlePos);

                                                }

                                                Minecraft.getInstance().particleEngine.createParticle(ModParticleTypes.GUN_STEAM.get(), pos.x, pos.y, pos.z, 0, -0.4, 0).setPower(0.125f);
                                            }
                                        }
                                    }
                                });
                            }
                    );

                }
        }


        }



    }


}
