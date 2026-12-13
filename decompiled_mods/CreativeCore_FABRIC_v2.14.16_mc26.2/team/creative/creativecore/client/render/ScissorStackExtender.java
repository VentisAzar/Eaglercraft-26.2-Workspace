package team.creative.creativecore.client.render;

import javax.annotation.Nullable;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public interface ScissorStackExtender {
   void setOverrideScissor(@Nullable ScreenRectangle var1);

   void clearOverrideScissor();
}
