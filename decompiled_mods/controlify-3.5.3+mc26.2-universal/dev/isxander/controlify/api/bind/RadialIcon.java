package dev.isxander.controlify.api.bind;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public record RadialIcon(RadialIcon.Content content, @Nullable Component overlay) {
   public static final RadialIcon EMPTY = new RadialIcon(new RadialIcon.Empty(), null);
   public static final Codec<RadialIcon> CODEC = RadialIcon.Definition.CODEC.flatXmap(RadialIcon.Definition::toRadialIcon, RadialIcon::toDefinition);

   public static RadialIcon model(Identifier model) {
      return new RadialIcon(new RadialIcon.Model(model), null);
   }

   public static RadialIcon texture(Identifier texture) {
      return new RadialIcon(new RadialIcon.Texture(texture), null);
   }

   public RadialIcon withOverlay(Component overlay) {
      return new RadialIcon(this.content, overlay);
   }

   private static DataResult<RadialIcon.Definition> toDefinition(RadialIcon icon) {
      return switch (icon.content()) {
         case RadialIcon.Model(Identifier model) -> DataResult.success(new RadialIcon.Definition(Optional.of(model), Optional.empty()));
         case RadialIcon.Texture(Identifier texture) -> DataResult.success(new RadialIcon.Definition(Optional.empty(), Optional.of(texture)));
         default -> DataResult.error(() -> "Only model and texture radial icons can be serialized");
      };
   }

   public sealed interface Content permits RadialIcon.Empty, RadialIcon.Model, RadialIcon.Texture {
   }

   private record Definition(Optional<Identifier> model, Optional<Identifier> texture) {
      private static final Codec<RadialIcon.Definition> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Identifier.CODEC.optionalFieldOf("model").forGetter(RadialIcon.Definition::model),
               Identifier.CODEC.optionalFieldOf("texture").forGetter(RadialIcon.Definition::texture)
            )
            .apply(instance, RadialIcon.Definition::new)
      );

      private DataResult<RadialIcon> toRadialIcon() {
         return this.model.isPresent() == this.texture.isPresent()
            ? DataResult.error(() -> "Radial icon must define exactly one of 'model' or 'texture'")
            : DataResult.success(this.model.map(RadialIcon::model).orElseGet(() -> RadialIcon.texture(this.texture.orElseThrow())));
      }
   }

   public record Empty() implements RadialIcon.Content {
   }

   public record Model(Identifier id) implements RadialIcon.Content {
   }

   public record Texture(Identifier id) implements RadialIcon.Content {
   }
}
