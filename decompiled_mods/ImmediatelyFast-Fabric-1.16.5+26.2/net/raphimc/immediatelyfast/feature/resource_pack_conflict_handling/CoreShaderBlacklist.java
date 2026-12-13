package net.raphimc.immediatelyfast.feature.resource_pack_conflict_handling;

import java.util.Set;
import net.minecraft.resources.Identifier;

public class CoreShaderBlacklist {
   private static final Set<Identifier> BLACKLIST = Set.of(
      Identifier.withDefaultNamespace("core/text"), Identifier.withDefaultNamespace("core/text_background")
   );

   public static Set<Identifier> getBlacklist() {
      return BLACKLIST;
   }
}
