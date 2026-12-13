package net.fabricmc.fabric.impl.creativetab;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Builder;

public final class FabricCreativeModeTabBuilderImpl extends Builder {
   private boolean hasDisplayName = false;

   public FabricCreativeModeTabBuilderImpl() {
      super(null, -1);
   }

   public Builder title(Component displayName) {
      this.hasDisplayName = true;
      return super.title(displayName);
   }

   public CreativeModeTab build() {
      if (!this.hasDisplayName) {
         throw new IllegalStateException("No display name set for CreativeModeTab");
      } else {
         return super.build();
      }
   }
}
