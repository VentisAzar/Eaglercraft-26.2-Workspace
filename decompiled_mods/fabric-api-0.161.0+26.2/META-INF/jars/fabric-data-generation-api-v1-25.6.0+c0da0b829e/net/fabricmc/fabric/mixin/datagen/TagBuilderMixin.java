package net.fabricmc.fabric.mixin.datagen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.fabric.impl.datagen.ForcedTagEntry;
import net.fabricmc.fabric.impl.datagen.TagBuilderHooks;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TagBuilder.class)
public abstract class TagBuilderMixin implements TagBuilderHooks {
   @Unique
   private final List<TagEntry> remove = new ArrayList<>();
   @Unique
   private boolean replace = false;

   @Shadow
   public abstract TagBuilder add(TagEntry var1);

   @Override
   public void fabric_setReplace(boolean replace) {
      this.replace = replace;
   }

   @Override
   public boolean fabric_isReplaced() {
      return this.replace;
   }

   @Override
   public void fabric_forceAddTag(Identifier tag) {
      this.add(new ForcedTagEntry(tag));
   }

   @Override
   public List<TagEntry> fabric_getRemove() {
      return Collections.unmodifiableList(this.remove);
   }

   @Override
   public void fabric_removeElement(Identifier id) {
      this.remove.add(TagEntry.element(id));
   }

   @Override
   public void fabric_removeTag(Identifier tag) {
      this.remove.add(TagEntry.tag(tag));
   }
}
