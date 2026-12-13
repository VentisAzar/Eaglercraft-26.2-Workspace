package com.crispytwig.naturalist.world.entity.variant;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;

public final class LegacyVariantRemap {
   private static final Map<String, String> BIRD_VARIANTS = Map.of(
      "naturalist:bluejay",
      "naturalist:blue_jay",
      "naturalist:cardinal",
      "naturalist:northern_cardinal",
      "naturalist:robin",
      "naturalist:american_robin",
      "naturalist:sparrow",
      "naturalist:white_throated_sparrow",
      "naturalist:canary",
      "naturalist:american_robin",
      "naturalist:finch",
      "naturalist:carolina_chickadee"
   );
   private static final Set<String> LEGACY_SNAKES = Set.of("naturalist:coral_snake", "naturalist:rattlesnake");

   private LegacyVariantRemap() {
   }

   public static void apply(CompoundTag tag) {
      if (tag != null) {
         Optional<String> maybeId = tag.getString("id");
         if (!maybeId.isEmpty()) {
            String id = maybeId.get();
            if (id.startsWith("naturalist:")) {
               String birdVariant = BIRD_VARIANTS.get(id);
               if (birdVariant != null) {
                  tag.putString("id", "naturalist:bird");
                  tag.putString("Variant", birdVariant);
               } else if (LEGACY_SNAKES.contains(id)) {
                  tag.putString("id", "naturalist:snake");
                  tag.putString("Variant", id);
               }
            }
         }
      }
   }
}
