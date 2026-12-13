package net.fabricmc.fabric.impl.tag;

public interface MappedRegistryExtension {
   void fabric_applyPendingTagAliases();

   void fabric_refreshTags();
}
