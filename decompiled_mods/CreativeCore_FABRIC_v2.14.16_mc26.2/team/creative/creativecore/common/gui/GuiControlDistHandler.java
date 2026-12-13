package team.creative.creativecore.common.gui;

import java.util.List;
import net.minecraft.core.Holder.Reference;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import team.creative.creativecore.common.gui.flow.GuiSizeRule;
import team.creative.creativecore.common.gui.style.ControlFormatting;
import team.creative.creativecore.common.gui.style.ControlFormattingFlexible;

public interface GuiControlDistHandler {
   void setVisible(boolean var1);

   void setFixed();

   void setFixedX();

   void setFixedY();

   void setExpandable();

   void setExpandableX();

   void setExpandableY();

   boolean isExpandableX();

   boolean isExpandableY();

   void setDim(int var1, int var2);

   void setDim(GuiSizeRule var1);

   void setEnabled(boolean var1);

   void setTooltip(List<Component> var1);

   void setTooltip(String var1);

   void removeFormatting();

   void setFormatting(ControlFormatting var1);

   ControlFormattingFlexible setCustomFormatting();

   void playSound(Reference<SoundEvent> var1);

   void playSound(SoundEvent var1);

   void playSound(SoundEvent var1, float var2, float var3);

   void playSound(Reference<SoundEvent> var1, float var2, float var3);
}
