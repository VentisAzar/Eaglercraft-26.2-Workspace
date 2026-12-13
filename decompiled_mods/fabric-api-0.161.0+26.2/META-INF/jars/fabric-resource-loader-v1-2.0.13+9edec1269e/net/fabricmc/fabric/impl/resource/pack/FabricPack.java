package net.fabricmc.fabric.impl.resource.pack;

import java.util.Set;
import java.util.function.Predicate;

public interface FabricPack {
   default boolean fabric$isHidden() {
      return false;
   }

   default boolean fabric$parentsEnabled(Set<String> enabled) {
      return true;
   }

   default void fabric$setParentsPredicate(Predicate<Set<String>> predicate) {
   }
}
