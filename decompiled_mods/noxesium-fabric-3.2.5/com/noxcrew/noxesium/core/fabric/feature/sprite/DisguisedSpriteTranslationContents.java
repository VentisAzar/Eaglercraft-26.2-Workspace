package com.noxcrew.noxesium.core.fabric.feature.sprite;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ResolutionContext;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.FormattedText.ContentConsumer;
import net.minecraft.network.chat.FormattedText.StyledContentConsumer;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.objects.ObjectInfo;

public class DisguisedSpriteTranslationContents extends TranslatableContents {
   private static final String PLACEHOLDER = Character.toString('￼');
   private final ObjectInfo sprite;

   public DisguisedSpriteTranslationContents(ObjectInfo sprite, TranslatableContents serialized) {
      super(serialized.getKey(), serialized.getFallback(), serialized.getArgs());
      this.sprite = sprite;
   }

   public <T> Optional<T> visit(ContentConsumer<T> contentConsumer) {
      return contentConsumer.accept(this.sprite.defaultFallback());
   }

   public <T> Optional<T> visit(StyledContentConsumer<T> styledContentConsumer, Style style) {
      return styledContentConsumer.accept(style.withFont(this.sprite.fontDescription()), PLACEHOLDER);
   }

   public MutableComponent resolve(ResolutionContext context, int recursionDepth) {
      return MutableComponent.create(this);
   }

   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o instanceof DisguisedSpriteTranslationContents that) {
         return !super.equals(o) ? false : Objects.equals(this.sprite, that.sprite);
      } else {
         return false;
      }
   }

   public int hashCode() {
      return Objects.hash(super.hashCode(), this.sprite);
   }
}
