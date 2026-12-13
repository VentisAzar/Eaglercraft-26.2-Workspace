package net.caffeinemc.mods.sodium.client.render.vertex;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import org.jspecify.annotations.Nullable;

public class VertexConsumerUtils {
   public static @Nullable VertexBufferWriter convertOrLog(VertexConsumer consumer) {
      VertexBufferWriter writer = VertexBufferWriter.tryOf(consumer);
      if (writer == null) {
         VertexConsumerTracker.logBadConsumer(consumer);
      }

      return writer;
   }
}
