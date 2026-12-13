package dev.worldgen.lithostitched.duck;

import dev.worldgen.lithostitched.worldgen.attribute.LithostitchedEnvironmentAttributes;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import net.minecraft.world.level.Level;

public interface StructureAttributesHolder {
   EnvironmentAttributeMap getPreviousStructureAttributes();

   EnvironmentAttributeMap getStructureAttributes();

   void updateStructureAttributes(EnvironmentAttributeMap var1);

   long getTicksSinceUpdated();

   void incrementTicksSinceUpdated();

   default boolean shouldFadeMusic() {
      boolean resetMusic = this.getPreviousStructureAttributes().contains(LithostitchedEnvironmentAttributes.RESET_MUSIC)
         || this.getStructureAttributes().contains(LithostitchedEnvironmentAttributes.RESET_MUSIC);
      return resetMusic && this.getTicksSinceUpdated() <= 40L;
   }

   static StructureAttributesHolder from(Level level) {
      return (StructureAttributesHolder)level;
   }
}
