package net.fabricmc.fabric.mixin.tag;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TagEntry.class)
public interface TagEntryAccessor {
   @Accessor("id")
   Identifier fabric_getId();

   @Accessor("tag")
   boolean fabric_getTag();
}
