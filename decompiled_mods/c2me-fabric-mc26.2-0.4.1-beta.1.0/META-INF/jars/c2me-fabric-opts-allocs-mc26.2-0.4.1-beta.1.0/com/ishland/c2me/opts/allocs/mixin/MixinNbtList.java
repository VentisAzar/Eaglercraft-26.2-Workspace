package com.ishland.c2me.opts.allocs.mixin;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ListTag.class)
public abstract class MixinNbtList {
   @Shadow
   @Final
   private List<Tag> list;

   @Overwrite
   public ListTag copy() {
      List<Tag> list = new ObjectArrayList(this.list.size());

      for (Tag nbtElement : this.list) {
         list.add(nbtElement.copy());
      }

      return new ListTag(list);
   }

   @ModifyArg(method = "<init>()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/ListTag;<init>(Ljava/util/List;)V"), index = 0)
   private static List<Tag> modifyList(List<Tag> list) {
      return new ObjectArrayList();
   }
}
