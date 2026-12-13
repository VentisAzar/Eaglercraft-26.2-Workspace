package net.fabricmc.fabric.impl.tag;

import java.util.Map;
import java.util.Set;
import net.minecraft.tags.TagKey;

public interface TagAliasEnabledRegistryLookup {
   void fabric_loadTagAliases(Map<TagKey<?>, Set<TagKey<?>>> var1);
}
