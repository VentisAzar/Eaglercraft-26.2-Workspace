package dev.architectury.utils;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.utils.fabric.GameInstanceImpl;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

public final class GameInstance {
   @Nullable
   @ExpectPlatform
   @Transformed
   public static MinecraftServer getServer() {
      return GameInstanceImpl.getServer();
   }
}
