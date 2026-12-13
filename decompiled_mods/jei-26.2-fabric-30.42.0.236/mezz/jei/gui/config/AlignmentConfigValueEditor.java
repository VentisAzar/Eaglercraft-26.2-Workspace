package mezz.jei.gui.config;

import java.util.Optional;
import net.mezzdev.config.gui.api.ConfigInfo;
import net.mezzdev.config.gui.api.ConfigValueLocalization;
import net.mezzdev.config.gui.api.IConfigScreenValue;
import net.mezzdev.config.gui.api.IConfigValueEditor;
import net.mezzdev.config.gui.api.IConfigValuePopup;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;

final class AlignmentConfigValueEditor implements IConfigValueEditor<Alignment> {
   private static final int CONTROL_WIDTH = 24;
   private static final int CONTROL_HEIGHT = 24;

   public int getControlWidth(IConfigScreenValue<Alignment> configValue, Alignment value) {
      return 24;
   }

   public int getControlHeight(IConfigScreenValue<Alignment> configValue, Alignment value) {
      return 24;
   }

   public void draw(
      GuiGraphicsExtractor guiGraphics, Rect2i area, IConfigScreenValue<Alignment> configValue, Alignment value, boolean hovered, boolean hasPendingChange
   ) {
      AlignmentGridRenderer.drawIcon(guiGraphics, area, value);
   }

   public Optional<ConfigInfo> getTooltipInfo(
      Rect2i area, IConfigScreenValue<Alignment> configValue, Alignment value, boolean hasPendingChange, double mouseX, double mouseY
   ) {
      return !area.contains((int)mouseX, (int)mouseY)
         ? Optional.empty()
         : Optional.of(new ConfigInfo(ConfigValueLocalization.getName(configValue), ConfigValueLocalization.getValueName(configValue, value)));
   }

   public Optional<IConfigValuePopup<Alignment>> createPopup(
      Rect2i area, IConfigScreenValue<Alignment> configValue, Alignment value, double mouseX, double mouseY, int button
   ) {
      return button != 0 ? Optional.empty() : Optional.of(new AlignmentSelectorPopup(value));
   }
}
