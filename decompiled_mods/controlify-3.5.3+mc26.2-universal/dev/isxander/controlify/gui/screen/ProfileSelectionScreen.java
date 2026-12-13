package dev.isxander.controlify.gui.screen;

import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.buttonguide.ButtonGuideApi;
import dev.isxander.controlify.api.buttonguide.ButtonGuidePredicate;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.config.settings.device.DeviceSettings;
import dev.isxander.controlify.config.settings.profile.ProfileSettings;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.id.ControllerType;
import dev.isxander.controlify.screenop.ScreenControllerEventListener;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.MinecraftUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.ScrollableLayout.ReserveStrategy;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class ProfileSelectionScreen extends Screen implements ScreenControllerEventListener {
   private static final int CARD_WIDTH = 128;
   private static final int CARD_HEIGHT = 104;
   private static final int CARD_SPACING = 6;
   private static final int ICON_SIZE = 44;
   private final Screen parent;
   private final List<ProfileSelectionScreen.ProfileCard> profileCards = new ArrayList<>();
   private HeaderAndFooterLayout layout;
   private ContainerEventHandler profileGridContainer;
   private Button rememberButton;
   private Button onceButton;
   private Button deleteButton;
   private int selectedProfileIndex;
   private int initialFocusIndex;

   public ProfileSelectionScreen(Screen parent) {
      super(Component.translatable("controlify.gui.profile_selection.title"));
      this.parent = parent;
      this.selectedProfileIndex = Controlify.instance().config().getActiveProfileIndex();
      this.initialFocusIndex = this.selectedProfileIndex;
   }

   protected void init() {
      this.profileCards.clear();
      this.profileGridContainer = null;
      this.layout = new HeaderAndFooterLayout(this);
      this.layout.addTitleHeader(this.title, this.font);
      int availableWidth = Math.max(128, this.width - 8);
      int columns = Math.max(1, (availableWidth + 6) / 134);
      GridLayout profileGrid = new GridLayout().spacing(6);
      RowHelper row = profileGrid.createRowHelper(columns);
      Controlify.instance().config().getSettings().profileSettings().forEach((index, profile) -> {
         ProfileSelectionScreen.ProfileCard card = new ProfileSelectionScreen.ProfileCard(index, profile);
         this.profileCards.add(card);
         row.addChild(card);
      });
      row.addChild(new ProfileSelectionScreen.CreateProfileCard());
      profileGrid.arrangeElements();
      GridLayout scrollContent = new GridLayout();
      scrollContent.addChild(profileGrid, 0, 0, settings -> settings.paddingTop(10));
      scrollContent.arrangeElements();
      ScrollableLayout scrollable = new ScrollableLayout(this.minecraft, scrollContent, this.layout.getContentHeight(), ReserveStrategy.RIGHT);
      scrollable.setScrollbarSpacing(0);
      scrollable.setMinWidth(columns * 128 + Math.max(0, columns - 1) * 6);
      scrollable.setMaxHeight(this.layout.getContentHeight());
      scrollable.setMinHeight(this.layout.getContentHeight());
      scrollable.visitWidgets(widget -> {
         if (widget instanceof ContainerEventHandler container) {
            this.profileGridContainer = container;
         }
      });
      this.layout.addToContents(scrollable, LayoutSettings::alignHorizontallyCenter);
      LinearLayout footer = LinearLayout.horizontal().spacing(6);
      this.rememberButton = (Button)footer.addChild(
         Button.builder(Component.translatable("controlify.gui.profile_selection.remember"), button -> this.switchProfile(this.selectedProfileIndex, true))
            .width(90)
            .tooltip(Tooltip.create(Component.translatable("controlify.gui.profile_selection.remember.tooltip")))
            .build()
      );
      this.onceButton = (Button)footer.addChild(
         Button.builder(Component.translatable("controlify.gui.profile_selection.once"), button -> this.switchProfile(this.selectedProfileIndex, false))
            .width(90)
            .tooltip(Tooltip.create(Component.translatable("controlify.gui.profile_selection.once.tooltip")))
            .build()
      );
      this.deleteButton = (Button)footer.addChild(
         Button.builder(Component.translatable("controlify.gui.profile_selection.delete"), button -> this.confirmDeleteProfile())
            .width(90)
            .tooltip(Tooltip.create(Component.translatable("controlify.gui.profile_selection.delete.tooltip")))
            .build()
      );
      Button backButton = (Button)footer.addChild(Button.builder(CommonComponents.GUI_BACK, button -> this.onClose()).width(90).build());
      this.layout.addToFooter(footer);
      ButtonGuideApi.addGuideToButton(this.rememberButton, ControlifyBindings.GUI_PRESS, ButtonGuidePredicate.always());
      ButtonGuideApi.addGuideToButton(this.onceButton, ControlifyBindings.GUI_ABSTRACT_ACTION_1, ButtonGuidePredicate.always());
      ButtonGuideApi.addGuideToButton(this.deleteButton, ControlifyBindings.GUI_ABSTRACT_ACTION_2, ButtonGuidePredicate.always());
      ButtonGuideApi.addGuideToButton(backButton, ControlifyBindings.GUI_BACK, ButtonGuidePredicate.always());
      this.layout.visitWidgets(x$0 -> this.addRenderableWidget(x$0));
      this.repositionElements();
      this.updateActionButtons();
   }

   protected void setInitialFocus() {
      ProfileSelectionScreen.ProfileCard target = this.profileCards
         .stream()
         .filter(card -> card.profileIndex == this.initialFocusIndex)
         .findFirst()
         .orElse(null);
      if (target != null && this.profileGridContainer != null) {
         this.setFocused(this.profileGridContainer);
         this.profileGridContainer.setFocused(target);
      } else {
         super.setInitialFocus();
      }
   }

   protected void repositionElements() {
      this.layout.arrangeElements();
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(graphics, mouseX, mouseY, partialTick);
      Identifier headerTexture = this.minecraft.level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
      graphics.blit(RenderPipelines.GUI_TEXTURED, headerTexture, 0, this.layout.getHeaderHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
      Identifier footerTexture = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;
      graphics.blit(RenderPipelines.GUI_TEXTURED, footerTexture, 0, this.height - this.layout.getFooterHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
   }

   @Override
   public void onControllerInput(ControllerEntity controller) {
      if (this.selectedProfileIndex >= 0 && ControlifyBindings.GUI_ABSTRACT_ACTION_1.on(controller).justPressed()) {
         this.switchProfile(this.selectedProfileIndex, false);
      } else if (this.deleteButton.active && ControlifyBindings.GUI_ABSTRACT_ACTION_2.on(controller).justPressed()) {
         this.confirmDeleteProfile();
      }
   }

   public void onClose() {
      MinecraftUtil.setScreen(this.parent);
   }

   private void selectProfile(int profileIndex) {
      if (this.selectedProfileIndex != profileIndex) {
         this.selectedProfileIndex = profileIndex;
         this.updateActionButtons();
      }
   }

   private void selectCreateProfile() {
      if (this.selectedProfileIndex != -1) {
         this.selectedProfileIndex = -1;
         this.updateActionButtons();
      }
   }

   private void updateActionButtons() {
      boolean hasProfile = this.selectedProfileIndex >= 0;
      if (this.rememberButton != null) {
         this.rememberButton.active = hasProfile;
      }

      if (this.onceButton != null) {
         this.onceButton.active = hasProfile;
      }

      if (this.deleteButton != null) {
         this.deleteButton.active = hasProfile && this.selectedProfileIndex != Controlify.instance().config().getActiveProfileIndex();
      }
   }

   private void switchProfile(int profileIndex, boolean remember) {
      try {
         if (!Controlify.instance().switchProfile(profileIndex, remember)) {
            this.showFailureToast("controlify.toast.profile_switch.locked");
            return;
         }

         MinecraftUtil.setScreen(this.parent);
      } catch (IOException e) {
         CUtil.LOGGER.error("Failed to switch Controlify profile", e);
         this.showFailureToast("controlify.toast.profile_switch.failed");
      }
   }

   private void createProfile() {
      try {
         int profileIndex = Controlify.instance().config().createProfile();
         this.selectedProfileIndex = profileIndex;
         this.initialFocusIndex = profileIndex;
         this.rebuildWidgets();
      } catch (IOException | ArithmeticException e) {
         CUtil.LOGGER.error("Failed to create Controlify profile", e);
         this.showFailureToast("controlify.toast.profile_create.failed");
      }
   }

   private void confirmDeleteProfile() {
      if (this.selectedProfileIndex >= 0 && this.selectedProfileIndex != Controlify.instance().config().getActiveProfileIndex()) {
         int profileIndex = this.selectedProfileIndex;
         ProfileSettings profile = Controlify.instance().config().getSettings().getProfileSettings(profileIndex);
         if (profile != null) {
            Component name = this.profileName(profileIndex, profile);
            MinecraftUtil.setScreen(
               new ConfirmScreen(
                  confirmed -> {
                     MinecraftUtil.setScreen(this);
                     if (confirmed) {
                        this.deleteProfile(profileIndex);
                     }
                  },
                  Component.translatable("controlify.gui.profile_selection.delete.confirm.title"),
                  Component.translatable("controlify.gui.profile_selection.delete.confirm.message", new Object[]{name}),
                  Component.translatable("controlify.gui.profile_selection.delete"),
                  CommonComponents.GUI_CANCEL
               )
            );
         }
      }
   }

   private void deleteProfile(int profileIndex) {
      try {
         if (!Controlify.instance().config().deleteProfile(profileIndex)) {
            this.showFailureToast("controlify.toast.profile_delete.locked");
            return;
         }

         this.selectedProfileIndex = Controlify.instance().config().getActiveProfileIndex();
         this.initialFocusIndex = this.selectedProfileIndex;
         this.rebuildWidgets();
      } catch (IOException e) {
         CUtil.LOGGER.error("Failed to delete Controlify profile", e);
         this.showFailureToast("controlify.toast.profile_delete.failed");
      }
   }

   private void showFailureToast(String messageKey) {
      MinecraftUtil.sendToast(Component.translatable("controlify.toast.profile.title"), Component.translatable(messageKey), false);
   }

   private ProfileSelectionScreen.ControllerDisplay controllerDisplay(ProfileSettings profile) {
      if (profile.controllerUid == null) {
         return new ProfileSelectionScreen.ControllerDisplay(
            Component.translatable("controlify.gui.profile_selection.automatic"), ControllerType.DEFAULT.getIconSprite()
         );
      }

      ControllerEntity connected = Controlify.instance()
         .getControllerManager()
         .flatMap(manager -> manager.getConnectedControllers().stream().filter(controller -> profile.controllerUid.equals(controller.uid())).findFirst())
         .orElse(null);
      if (connected != null) {
         return new ProfileSelectionScreen.ControllerDisplay(Component.literal(connected.name()), connected.info().type().getIconSprite());
      }

      DeviceSettings device = Controlify.instance().config().getSettings().deviceSettings().get(profile.controllerUid);
      return device != null
         ? new ProfileSelectionScreen.ControllerDisplay(Component.literal(device.name), device.controllerType.withPrefix("controllers/"))
         : new ProfileSelectionScreen.ControllerDisplay(Component.literal(profile.controllerUid), ControllerType.DEFAULT.getIconSprite());
   }

   private Component profileName(int profileIndex, ProfileSettings profile) {
      int displayedIndex = profileIndex + 1;
      return profile.name == null
         ? Component.translatable("controlify.gui.carousel.entry.profile", new Object[]{displayedIndex})
         : Component.translatable("controlify.gui.carousel.entry.named_profile", new Object[]{displayedIndex, profile.name});
   }

   private Component trim(Component text, int maxWidth) {
      String value = text.getString();
      return (Component)(this.font.width(value) <= maxWidth
         ? text
         : Component.literal(this.font.plainSubstrByWidth(value, Math.max(0, maxWidth - this.font.width("..."))) + "..."));
   }

   private void extractCardBackground(GuiGraphicsExtractor graphics, AbstractButton card, boolean activeProfile) {
      boolean focused = card.isFocused() && this.getFocused() == this.profileGridContainer;
      int background = focused ? -584044496 : (card.isHovered() ? -869980891 : -1441787888);
      int border = focused ? -1 : (card.isHovered() ? -5592406 : -11184811);
      graphics.fill(card.getX() + 1, card.getY() + 1, card.getRight() - 1, card.getBottom() - 1, background);
      graphics.outline(card.getX(), card.getY(), card.getWidth(), card.getHeight(), border);
      if (activeProfile) {
         graphics.fill(card.getX() + 2, card.getY() + 2, card.getX() + 5, card.getBottom() - 2, -11141291);
      }
   }

   private record ControllerDisplay(Component name, Identifier icon) {
   }

   private class CreateProfileCard extends AbstractButton {
      private CreateProfileCard() {
         super(0, 0, 128, 104, Component.translatable("controlify.gui.profile_selection.create"));
      }

      public void onPress(InputWithModifiers input) {
         ProfileSelectionScreen.this.createProfile();
      }

      public void setFocused(boolean focused) {
         super.setFocused(focused);
         if (focused) {
            ProfileSelectionScreen.this.selectCreateProfile();
         }
      }

      protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
         ProfileSelectionScreen.this.extractCardBackground(graphics, this, false);
         int centerX = this.getX() + this.getWidth() / 2;
         int plusY = this.getY() + 31;
         graphics.fill(centerX - 2, plusY - 14, centerX + 3, plusY + 15, -1);
         graphics.fill(centerX - 14, plusY - 2, centerX + 15, plusY + 3, -1);
         graphics.centeredText(ProfileSelectionScreen.this.font, this.getMessage(), centerX, this.getY() + 70, -1);
      }

      protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
         this.defaultButtonNarrationText(output);
      }
   }

   private class ProfileCard extends AbstractButton {
      private final int profileIndex;
      private final Component profileName;
      private final ProfileSelectionScreen.ControllerDisplay controller;

      private ProfileCard(int profileIndex, ProfileSettings profile) {
         super(0, 0, 128, 104, ProfileSelectionScreen.this.profileName(profileIndex, profile));
         this.profileIndex = profileIndex;
         this.profileName = this.getMessage();
         this.controller = ProfileSelectionScreen.this.controllerDisplay(profile);
      }

      public void onPress(InputWithModifiers input) {
         ProfileSelectionScreen.this.switchProfile(this.profileIndex, true);
      }

      public void onClick(MouseButtonEvent event, boolean doubleClick) {
         ProfileSelectionScreen.this.selectProfile(this.profileIndex);
      }

      public void setFocused(boolean focused) {
         super.setFocused(focused);
         if (focused) {
            ProfileSelectionScreen.this.selectProfile(this.profileIndex);
         }
      }

      protected void extractContents(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
         boolean activeProfile = Controlify.instance().config().getActiveProfileIndex() == this.profileIndex;
         ProfileSelectionScreen.this.extractCardBackground(graphics, this, activeProfile);
         int centerX = this.getX() + this.getWidth() / 2;
         int iconX = centerX - 22;
         int iconY = this.getY() + 7;
         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, this.controller.icon(), iconX, iconY, 44, 44);
         graphics.centeredText(
            ProfileSelectionScreen.this.font, ProfileSelectionScreen.this.trim(this.profileName, this.getWidth() - 10), centerX, this.getY() + 56, -1
         );
         graphics.centeredText(
            ProfileSelectionScreen.this.font,
            ProfileSelectionScreen.this.trim(this.controller.name(), this.getWidth() - 10),
            centerX,
            this.getY() + 70,
            -6250336
         );
         if (activeProfile) {
            graphics.centeredText(
               ProfileSelectionScreen.this.font,
               Component.translatable("controlify.gui.profile_selection.active").withStyle(ChatFormatting.GREEN),
               centerX,
               this.getY() + 86,
               -11141291
            );
         }
      }

      protected void updateWidgetNarration(@NonNull NarrationElementOutput output) {
         this.defaultButtonNarrationText(output);
      }
   }
}
