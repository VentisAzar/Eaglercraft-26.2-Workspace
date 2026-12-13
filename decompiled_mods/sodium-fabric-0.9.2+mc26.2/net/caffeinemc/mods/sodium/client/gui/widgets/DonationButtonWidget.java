package net.caffeinemc.mods.sodium.client.gui.widgets;

import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.network.chat.Component;

public class DonationButtonWidget {
   private static final int DONATE_BUTTON_WIDTH = 100;
   private static final int CLOSE_BUTTON_MARGIN = 3;
   private final FlatButtonWidget hideDonateButton;
   private final FlatButtonWidget donateButtonText;
   private boolean donateButtonEnabled;

   public DonationButtonWidget(VideoSettingsScreen parent, Runnable openDonationPage, Runnable hideDonationButton) {
      this.hideDonateButton = new FlatButtonWidget(
         new Dim2i(parent.getLimitX() - 20 - 5, parent.getY(), 20, 20), Component.literal("x"), hideDonationButton, true, false
      );
      this.donateButtonText = new FlatButtonWidget(
         new Dim2i(this.hideDonateButton.getX() - 3 - 100, parent.getY(), 100, 20),
         Component.translatable("sodium.options.buttons.donate"),
         openDonationPage,
         true,
         false
      );
      this.updateDisplay(parent, !SodiumClientMod.options().notifications.hasClearedDonationButton);
   }

   public void updateDisplay(VideoSettingsScreen parent, boolean enabled) {
      this.donateButtonEnabled = enabled;
      parent.setWidgetPresence(this.hideDonateButton, this.donateButtonEnabled);
      parent.setWidgetPresence(this.donateButtonText, this.donateButtonEnabled);
   }

   public int getWidth() {
      return this.donateButtonEnabled ? 133 : 0;
   }
}
