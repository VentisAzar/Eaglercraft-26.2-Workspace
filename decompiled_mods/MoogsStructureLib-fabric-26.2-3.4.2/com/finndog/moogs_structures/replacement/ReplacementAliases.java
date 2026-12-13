package com.finndog.moogs_structures.replacement;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.finndog.moogs_structures.config.ReplaceVanillaManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;

public final class ReplacementAliases {
   private static volatile ReplacementAliases.Snapshot current = ReplacementAliases.Snapshot.EMPTY;

   private ReplacementAliases() {
   }

   public static void rebuild() {
      Map<Identifier, ReplaceVanillaManager.Replacement> byVanilla = new HashMap<>();
      Map<Identifier, ReplaceVanillaManager.Replacement> byReplacement = new HashMap<>();

      for (ReplaceVanillaManager.Replacement replacement : ReplaceVanillaManager.getReplacements()) {
         if (replacement.replacementStructure() != null && ReplaceVanillaManager.isActive(replacement)) {
            byVanilla.put(replacement.vanillaStructure(), replacement);
            byReplacement.put(replacement.replacementStructure(), replacement);
         }
      }

      current = new ReplacementAliases.Snapshot(Map.copyOf(byVanilla), Map.copyOf(byReplacement));
      if (MoogsStructuresCommon.LOGGER.isDebugEnabled()) {
         MoogsStructuresCommon.LOGGER
            .debug(
               "Moogs Structures: active structure aliases: {}",
               byVanilla.isEmpty()
                  ? "none"
                  : byVanilla.values().stream().map(r -> r.vanillaStructure() + " -> " + r.replacementStructure()).collect(Collectors.joining(", "))
            );
      }
   }

   public static ReplacementAliases.Snapshot snapshot() {
      return current;
   }

   public static boolean hasAny() {
      return current.hasAny();
   }

   public static Optional<ReplaceVanillaManager.Replacement> forVanilla(Identifier vanillaStructure) {
      return current.forVanilla(vanillaStructure);
   }

   public static Optional<ReplaceVanillaManager.Replacement> forReplacement(Identifier replacementStructure) {
      return current.forReplacement(replacementStructure);
   }

   public record Snapshot(Map<Identifier, ReplaceVanillaManager.Replacement> byVanilla, Map<Identifier, ReplaceVanillaManager.Replacement> byReplacement) {
      public static final ReplacementAliases.Snapshot EMPTY = new ReplacementAliases.Snapshot(Map.of(), Map.of());

      public boolean hasAny() {
         return !this.byVanilla.isEmpty();
      }

      public Optional<ReplaceVanillaManager.Replacement> forVanilla(Identifier vanillaStructure) {
         return Optional.ofNullable(this.byVanilla.get(vanillaStructure));
      }

      public Optional<ReplaceVanillaManager.Replacement> forReplacement(Identifier replacementStructure) {
         return Optional.ofNullable(this.byReplacement.get(replacementStructure));
      }
   }
}
