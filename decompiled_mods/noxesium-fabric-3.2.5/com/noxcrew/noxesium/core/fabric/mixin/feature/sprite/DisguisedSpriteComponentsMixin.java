package com.noxcrew.noxesium.core.fabric.mixin.feature.sprite;

import com.noxcrew.noxesium.api.feature.sprite.CustomSkullSprite;
import com.noxcrew.noxesium.api.feature.sprite.CustomSpriteRegistry;
import com.noxcrew.noxesium.api.feature.sprite.CustomSpriteType;
import com.noxcrew.noxesium.core.fabric.feature.sprite.DisguisedSpriteTranslationContents;
import com.noxcrew.noxesium.core.fabric.feature.sprite.SkullSprite;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.objects.ObjectInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TranslatableContents.class)
public abstract class DisguisedSpriteComponentsMixin {
   @Inject(method = "create", at = @At("RETURN"), cancellable = true)
   private static void createSkullContents(
      String string, Optional<String> optional, Optional<List<Object>> optional2, CallbackInfoReturnable<TranslatableContents> cir
   ) {
      CustomSpriteType type = CustomSpriteRegistry.parse(string);
      if (type != null) {
         if (type instanceof CustomSkullSprite skull) {
            UUID uuid = null;
            String texture = null;
            if (skull.raw()) {
               texture = skull.value();
            } else {
               String stringUuid = skull.value();

               try {
                  uuid = UUID.fromString(stringUuid);
               } catch (Exception var11) {
               }
            }

            ObjectInfo sprite = new SkullSprite(
               Optional.ofNullable(uuid), Optional.ofNullable(texture), skull.advance(), skull.ascent(), skull.scale(), skull.hat()
            );
            cir.setReturnValue(new DisguisedSpriteTranslationContents(sprite, (TranslatableContents)cir.getReturnValue()));
         } else {
            throw new RuntimeException("Unknown sprite type '" + type.type() + "'");
         }
      }
   }
}
