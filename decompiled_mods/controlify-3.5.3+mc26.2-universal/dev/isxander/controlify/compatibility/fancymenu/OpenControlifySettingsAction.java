package dev.isxander.controlify.compatibility.fancymenu;

import de.keksuccino.fancymenu.customization.action.Action;
import dev.isxander.controlify.gui.screen.ControlifySettingsScreen;
import dev.isxander.controlify.utils.MinecraftUtil;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class OpenControlifySettingsAction extends Action {
   public OpenControlifySettingsAction() {
      super("controlify:open-settings");
   }

   public boolean hasValue() {
      return false;
   }

   public void execute(@Nullable String s) {
      MinecraftUtil.setScreen(new ControlifySettingsScreen(MinecraftUtil.getScreen()));
   }

   @NotNull
   public Component getDisplayName() {
      return Component.translatable("controlify.gui.button");
   }

   @NotNull
   public Component getDescription() {
      return Component.empty();
   }

   @Nullable
   public Component getValueDisplayName() {
      return null;
   }

   @Nullable
   public String getValuePreset() {
      return "";
   }
}
