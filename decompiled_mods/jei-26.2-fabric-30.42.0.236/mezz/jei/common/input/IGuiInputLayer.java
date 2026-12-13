package mezz.jei.common.input;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface IGuiInputLayer extends IInputTarget, IMouseOverable {
   default void update(double mouseX, double mouseY) {
   }

   void draw(GuiGraphicsExtractor var1, int var2, int var3);
}
