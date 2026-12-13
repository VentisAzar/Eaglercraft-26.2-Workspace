package ca.fxco.moreculling.config;

import java.util.List;
import java.util.Set;
import me.fallenbreath.conditionalmixin.api.mixin.RestrictiveMixinConfigPlugin;

public class MixinConfigPlugin extends RestrictiveMixinConfigPlugin {
   public void onLoad(String mixinPackage) {
      super.onLoad(mixinPackage);
   }

   public String getRefMapperConfig() {
      return null;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }
}
