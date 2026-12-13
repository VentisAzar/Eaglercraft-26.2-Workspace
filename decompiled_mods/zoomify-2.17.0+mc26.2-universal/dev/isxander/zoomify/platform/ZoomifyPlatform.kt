package dev.isxander.zoomify.platform

import java.nio.file.Path
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft

public interface ZoomifyPlatform {
   @JvmStatic
   ZoomifyPlatform.Companion Companion = ZoomifyPlatform.Companion.$$INSTANCE;

   public val configDir: Path

   public abstract fun registerKeyMapping(keyMapping: KeyMapping) {
   }

   public abstract fun onClientTickEnd(block: (Minecraft) -> Unit) {
   }

   public abstract fun registerSimpleClientCommand(literal: String, executor: () -> Unit) {
   }

   public companion object {
      public final lateinit var instance: ZoomifyPlatform
         internal set
   }
}
