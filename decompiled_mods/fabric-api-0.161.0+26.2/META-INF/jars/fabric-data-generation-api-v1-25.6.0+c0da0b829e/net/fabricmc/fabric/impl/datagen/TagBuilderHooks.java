package net.fabricmc.fabric.impl.datagen;

import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagEntry;

public interface TagBuilderHooks {
   void fabric_setReplace(boolean var1);

   boolean fabric_isReplaced();

   void fabric_forceAddTag(Identifier var1);

   List<TagEntry> fabric_getRemove();

   void fabric_removeElement(Identifier var1);

   void fabric_removeTag(Identifier var1);
}
