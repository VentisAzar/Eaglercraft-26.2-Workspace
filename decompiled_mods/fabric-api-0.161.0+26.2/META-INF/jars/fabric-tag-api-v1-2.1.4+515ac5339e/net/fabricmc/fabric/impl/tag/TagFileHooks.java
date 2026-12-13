package net.fabricmc.fabric.impl.tag;

import java.util.List;
import net.minecraft.tags.TagEntry;

public interface TagFileHooks {
   void fabric_setRemove(List<TagEntry> var1);
}
