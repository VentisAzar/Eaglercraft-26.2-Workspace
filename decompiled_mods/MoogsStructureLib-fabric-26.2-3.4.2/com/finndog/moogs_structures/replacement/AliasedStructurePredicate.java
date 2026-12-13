package com.finndog.moogs_structures.replacement;

import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;

public final class AliasedStructurePredicate implements Predicate<Holder<Structure>> {
   private final Predicate<Holder<Structure>> original;
   private final Registry<Structure> registry;

   public AliasedStructurePredicate(Predicate<Holder<Structure>> original, Registry<Structure> registry) {
      this.original = original;
      this.registry = registry;
   }

   public boolean test(Holder<Structure> holder) {
      if (this.original.test(holder)) {
         return true;
      }

      Identifier id = holder.unwrapKey().<Identifier>map(ResourceKey::identifier).orElse(null);
      if (id == null) {
         return false;
      }

      ReplaceVanillaManager.Replacement replacement = ReplacementAliases.forReplacement(id).filter(r -> r.options().aliasLookups()).orElse(null);
      return replacement == null
         ? false
         : this.registry
            .get(ResourceKey.create(Registries.STRUCTURE, replacement.vanillaStructure()))
            .map(vanillaHolder -> this.original.test(vanillaHolder))
            .orElse(false);
   }
}
