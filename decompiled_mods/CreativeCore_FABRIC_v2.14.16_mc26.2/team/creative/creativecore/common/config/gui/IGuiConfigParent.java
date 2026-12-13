package team.creative.creativecore.common.config.gui;

import net.minecraft.core.HolderLookup.Provider;
import team.creative.creativecore.common.gui.IGuiParent;

public interface IGuiConfigParent extends IGuiParent {
   Provider provider();

   void setCustomData(Object var1);

   Object getCustomData();

   void changed();
}
