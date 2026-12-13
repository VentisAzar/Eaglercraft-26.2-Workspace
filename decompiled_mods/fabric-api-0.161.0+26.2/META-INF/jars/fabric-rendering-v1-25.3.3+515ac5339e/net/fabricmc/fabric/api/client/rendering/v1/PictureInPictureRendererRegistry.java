package net.fabricmc.fabric.api.client.rendering.v1;

import java.util.Objects;
import net.fabricmc.fabric.impl.client.rendering.PictureInPictureRendererRegistryImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public final class PictureInPictureRendererRegistry {
   public static void register(PictureInPictureRendererRegistry.Factory factory) {
      Objects.requireNonNull(factory, "factory");
      PictureInPictureRendererRegistryImpl.register(factory);
   }

   @NonExtendable
   public interface Context {
      Minecraft minecraft();
   }

   @FunctionalInterface
   public interface Factory {
      PictureInPictureRenderer<?> createRenderer(PictureInPictureRendererRegistry.Context var1);
   }
}
