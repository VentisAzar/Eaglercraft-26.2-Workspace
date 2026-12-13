package dev.isxander.controlify.bindings.defaults;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.bindings.input.Input;
import java.util.Arrays;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public record LayeredDefaultBindProvider(List<LayeredDefaultBindProvider.Layer> layers) implements DefaultBindProvider {
   public static final Codec<LayeredDefaultBindProvider> CODEC = Codec.list(LayeredDefaultBindProvider.Layer.CODEC)
      .xmap(LayeredDefaultBindProvider::new, LayeredDefaultBindProvider::layers);

   public static DefaultBindProvider of(LayeredDefaultBindProvider.Layer... layers) {
      return new LayeredDefaultBindProvider(Arrays.asList(layers));
   }

   @Nullable
   @Override
   public Input getDefaultBind(Identifier bindId) {
      for (LayeredDefaultBindProvider.Layer layer : this.layers()) {
         Input input = layer.provider().getDefaultBind(bindId);
         if (input != null) {
            return input;
         }

         if (layer.clearBelow()) {
            return null;
         }
      }

      return null;
   }

   public record Layer(DefaultBindProvider provider, boolean clearBelow) {
      public static final Codec<LayeredDefaultBindProvider.Layer> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               MapBackedDefaultBindProvider.MAP_CODEC.forGetter(layer -> (MapBackedDefaultBindProvider)layer.provider()),
               Codec.BOOL.fieldOf("clear_below").forGetter(LayeredDefaultBindProvider.Layer::clearBelow)
            )
            .apply(instance, LayeredDefaultBindProvider.Layer::new)
      );
   }
}
