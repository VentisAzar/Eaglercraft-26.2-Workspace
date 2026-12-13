package cc.cassian.mru.client.util;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface Overlay {
   void render(GuiGraphicsExtractor var1, DeltaTracker var2);
}
