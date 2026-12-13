package net.fabricmc.fabric.mixin.client.rendering;

import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Hud.class)
public interface HudAccessor {
   @Accessor("displayHealth")
   int fabric$getRenderHealthValue();

   @Invoker("getPlayerVehicleWithHealth")
   LivingEntity fabric$callGetRiddenEntity();

   @Invoker("getVehicleMaxHearts")
   int fabric$callGetHeartCount(LivingEntity var1);

   @Invoker("getVisibleVehicleHeartRows")
   int fabric$callGetHeartRows(int var1);

   @Invoker("getCameraPlayer")
   Player fabric$callGetCameraPlayer();
}
