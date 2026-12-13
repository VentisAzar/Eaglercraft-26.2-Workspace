package net.fabricmc.fabric.mixin.tag;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.List;
import net.fabricmc.fabric.api.tag.v1.FabricTagFile;
import net.fabricmc.fabric.impl.tag.TagFileHooks;
import net.fabricmc.fabric.impl.tag.TagRemovalInternals;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TagFile.class)
class TagFileMixin implements FabricTagFile, TagFileHooks {
   @Unique
   private List<TagEntry> remove = Collections.emptyList();

   @ModifyExpressionValue(
      method = "<clinit>",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;create(Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;"
      )
   )
   private static Codec<TagFile> modifyCodec(Codec<TagFile> original) {
      return TagRemovalInternals.modifyTagFileCodec(original);
   }

   @Override
   public List<TagEntry> remove() {
      return Collections.unmodifiableList(this.remove);
   }

   @Override
   public void fabric_setRemove(List<TagEntry> remove) {
      this.remove = remove;
   }
}
