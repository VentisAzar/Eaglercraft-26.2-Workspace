package dev.isxander.controlify.api.contextual;

import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.mixins.feature.guide.ingame.MinecraftAccessor;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.ApiStatus.Internal;

public record InGameContext(Minecraft client, LocalPlayer player, ClientLevel level, HitResult hitResult, ControllerEntity controller, GuideVerbosity verbosity)
   implements Context {
   @Internal
   public static InGameContext create(Minecraft minecraft, ControllerEntity controller) {
      HitResult hitResult = minecraft.hitResult;
      if (hitResult == null) {
         ((MinecraftAccessor)minecraft).controlify$invokePick(1.0F);
         hitResult = minecraft.hitResult;
      }

      return new InGameContext(
         minecraft,
         Objects.requireNonNull(minecraft.player, "player"),
         Objects.requireNonNull(minecraft.level, "level"),
         hitResult,
         controller,
         controller.settings().generic.guide.verbosity
      );
   }
}
