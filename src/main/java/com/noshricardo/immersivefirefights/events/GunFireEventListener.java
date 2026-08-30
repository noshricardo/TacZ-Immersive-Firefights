package com.noshricardo.immersivefirefights.events;


import com.mojang.authlib.yggdrasil.response.MinecraftTexturesPayload;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.noshricardo.immersivefirefights.ImmersiveFirefights;
import com.noshricardo.immersivefirefights.particle.ModParticleTypes;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.event.common.GunShootEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Vector3f;

@EventBusSubscriber(modid = ImmersiveFirefights.MODID)
public class GunFireEventListener {



    @SubscribeEvent
    public static void GunFireEvent(GunFireEvent event){
        if (event.getShooter().level() instanceof ServerLevel level){
            ItemStack stack = event.getGunItemStack();
            stack.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, customData -> {
                        return customData.update(tag -> {
                            int heat = tag.getInt("heat");

                            if (!tag.contains("heat")) {
                                tag.putInt("heat", 1);
                            } else {
                                if (heat < 100) {
                                    tag.putInt("heat", heat + 1);
                                }
                            }
                        });
                    }
            );
        }
        if (event.getShooter().level() instanceof ClientLevel level) {
            LivingEntity shooter = event.getShooter();

            ItemStack stack = event.getGunItemStack();

            int heat = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                    .getUnsafe()
                    .getInt("heat");

//            CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
//            if(!tag.contains("heat")){
//                tag.putInt("heat", 1);
//            }
//            int heat = tag.getInt("heat");
//            tag.putInt("heat", heat + 1);
//            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            IGun gun = IGun.getIGunOrNull(stack);
            assert gun != null;
            ResourceLocation gunID = gun.getGunId(stack);
            Vec3 lookAngle = shooter.getLookAngle();
            double yaw = Math.toRadians(shooter.getYRot());
            double pitch = Math.toRadians(shooter.getXRot());
            Vec3 pos = shooter.getEyePosition(0);//.add(lookAngle.scale(8));
            //float heat = gun.getHeatAmount(stack);

            Vec3 vel = lookAngle.scale(0.01).add(0 ,0.05, 0);

            // 1. Get the entity's eye position and look direction (handles yaw and pitch automatically)
            Vec3 eyePos = shooter.getEyePosition(0);
            Vec3 forward = shooter.getLookAngle(); // Normalized forward vector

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



            var clientIndexOpt =  TimelessAPI.getClientGunIndex(gunID);
            if (clientIndexOpt.isPresent()) {
                var clientIndex = clientIndexOpt.get();
                BedrockPart muzzle = clientIndex.getDefaultDisplay().getGunModel().getMuzzleFlashPosPath().getFirst();
                //clientIndex.getGunData().getHeatData().
                Vec3 muzzlePos = new Vec3(
                        muzzle.y + Math.sin(-yaw) + muzzle.x * Math.cos(-yaw),
                        muzzle.z,
                        muzzle.y * Math.cos(-yaw) + muzzle.x * Math.sin(-yaw)
                ).scale(0.03);
                muzzlePos = right.scale(muzzle.x).add(up.scale(muzzle.z-5)).add(forward.scale(muzzle.y)).scale(0.03);
                pos = pos.add(muzzlePos);

                //pos = pos.add( muzzlePos.scale(1).multiply(lookAngle));
            }

            //Particle particle = Minecraft.getInstance().particleEngine.createParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
            Particle particle = Minecraft.getInstance().particleEngine.createParticle(ModParticleTypes.GUN_SMOKE.get(), pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);


            assert particle != null;
            float baseColor = 0.5F;
            Vector3f hotColor = new Vector3f(20.0f, 20.0f, 1.0f);
            particle.setColor(baseColor + heat * 0.001f, baseColor + heat * 0.0001f, baseColor);
            particle.setColor(hotColor.x, hotColor.y, hotColor.z);
            particle.setPower(1);

            particle.scale(0.5f);
            particle.setLifetime(500000000);


            //Particle particle = new Particle(level, event.getShooter().getX(), event.getShooter().getY(), event.getShooter().getZ()) {
            //    @Override
            //    public void render(VertexConsumer vertexConsumer, Camera camera, float v) {
            //
            //    }
            //
            //    @Override
            //    public ParticleRenderType getRenderType() {
            //        return null;
            //    }
            //};
        }

    }






}
