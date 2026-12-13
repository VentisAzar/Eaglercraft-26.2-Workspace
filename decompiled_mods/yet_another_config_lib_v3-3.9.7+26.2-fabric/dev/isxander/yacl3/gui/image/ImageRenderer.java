package dev.isxander.yacl3.gui.image;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface ImageRenderer {
   int render(GuiGraphicsExtractor var1, int var2, int var3, int var4, float var5);

   void close();

   default void tick() {
   }
}
