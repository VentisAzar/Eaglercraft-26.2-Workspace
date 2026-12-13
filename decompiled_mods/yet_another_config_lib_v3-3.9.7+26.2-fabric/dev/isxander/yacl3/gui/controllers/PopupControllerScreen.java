package dev.isxander.yacl3.gui.controllers;

import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.utils.GuiUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.NonNull;

public class PopupControllerScreen extends Screen {
   private final YACLScreen backgroundYaclScreen;
   private final ControllerPopupWidget<?> controllerPopup;

   public PopupControllerScreen(YACLScreen backgroundYaclScreen, ControllerPopupWidget<?> controllerPopup) {
      super(controllerPopup.popupTitle());
      this.backgroundYaclScreen = backgroundYaclScreen;
      this.controllerPopup = controllerPopup;
   }

   protected void init() {
      this.addRenderableWidget(this.controllerPopup);
   }

   protected void repositionElements() {
      super.repositionElements();
      this.onClose();
   }

   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      this.controllerPopup.extractBackground(graphics, mouseX, mouseY, a);
      this.backgroundYaclScreen.extractRenderState(graphics, -1, -1, a);
      super.extractRenderState(graphics, mouseX, mouseY, a);
   }

   public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.backgroundYaclScreen.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
   }

   public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
      if (!super.mouseClicked(event, doubleClick)) {
         this.onClose();
         return false;
      } else {
         return true;
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      if (this.controllerPopup.mouseScrolled(mouseX, mouseY, horizontal, vertical)) {
         return true;
      }

      this.backgroundYaclScreen.mouseScrolled(mouseX, mouseY, horizontal, vertical);
      return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
   }

   public void mouseMoved(double mouseX, double mouseY) {
      this.controllerPopup.mouseMoved(mouseX, mouseY);
   }

   public boolean charTyped(@NonNull CharacterEvent characterEvent) {
      return this.controllerPopup.charTyped(characterEvent);
   }

   public boolean keyPressed(@NonNull KeyEvent keyEvent) {
      return this.controllerPopup.keyPressed(keyEvent);
   }

   public void tick() {
      super.tick();
      this.backgroundYaclScreen.tick();
   }

   public void onClose() {
      GuiUtils.setScreen(this.backgroundYaclScreen, true);
      this.controllerPopup.close();
   }
}
