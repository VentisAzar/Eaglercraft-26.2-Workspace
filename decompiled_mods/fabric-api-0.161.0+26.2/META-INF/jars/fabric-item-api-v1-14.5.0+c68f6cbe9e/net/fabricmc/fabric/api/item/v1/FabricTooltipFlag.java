package net.fabricmc.fabric.api.item.v1;

public interface FabricTooltipFlag {
   default boolean shouldDisplayAllInformation() {
      return false;
   }
}
