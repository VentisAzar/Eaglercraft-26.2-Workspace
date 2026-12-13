package com.geckolib.util;

import com.mojang.blaze3d.Blaze3D;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public final class ClientUtil {
   public static @Nullable Player getClientPlayer() {
      return Minecraft.getInstance().player;
   }

   public static @Nullable Level getLevel() {
      return Minecraft.getInstance().level;
   }

   public static boolean clientPlayerHasCape() {
      LocalPlayer player = Minecraft.getInstance().player;
      return player != null && player.getSkin().cape() != null;
   }

   public static Vec3 getCameraPos() {
      return Minecraft.getInstance().gameRenderer.mainCamera().position();
   }

   public static boolean isFirstPerson() {
      return Minecraft.getInstance().options.getCameraType().isFirstPerson();
   }

   public static MoonPhase getClientMoonPhase() {
      return Minecraft.getInstance().levelRenderer.levelRenderState.skyRenderState.moonPhase;
   }

   public static double getCurrentTick() {
      return getCurrentTick(null);
   }

   public static double getCurrentTick(@Nullable Float partialTick) {
      Minecraft mc = Minecraft.getInstance();
      return mc.level != null
         ? (double)mc.level.getGameTime() + (partialTick != null ? partialTick : mc.getDeltaTracker().getGameTimeDeltaPartialTick(false))
         : Blaze3D.getTime() * 20.0;
   }

   @Internal
   public static int getVisibleEntityCount() {
      Minecraft mc = Minecraft.getInstance();
      return mc.level == null ? 0 : mc.levelRenderer.levelRenderState.entityRenderStates.size();
   }

   private ClientUtil() {
   }
}
