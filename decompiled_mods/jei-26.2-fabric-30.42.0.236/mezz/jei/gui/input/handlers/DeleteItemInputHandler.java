package mezz.jei.gui.input.handlers;

import java.util.Optional;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.config.GiveMode;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.gui.JeiTooltip;
import mezz.jei.common.input.IInputTarget;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.interaction.IInputInteraction;
import mezz.jei.common.input.interaction.InputAction;
import mezz.jei.common.network.IConnectionToServer;
import mezz.jei.common.network.packets.PacketDeletePlayerItem;
import mezz.jei.common.util.ServerCommandUtil;
import mezz.jei.gui.overlay.ingredients.IIngredientGrid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class DeleteItemInputHandler implements IInputTarget {
   private final IIngredientGrid ingredientGrid;
   private final IClientToggleState toggleState;
   private final IClientConfig clientConfig;
   private final IConnectionToServer serverConnection;
   private final IIngredientManager ingredientManager;

   public DeleteItemInputHandler(
      IIngredientGrid ingredientGrid,
      IClientToggleState toggleState,
      IClientConfig clientConfig,
      IConnectionToServer serverConnection,
      IIngredientManager ingredientManager
   ) {
      this.ingredientGrid = ingredientGrid;
      this.toggleState = toggleState;
      this.clientConfig = clientConfig;
      this.serverConnection = serverConnection;
      this.ingredientManager = ingredientManager;
   }

   @Override
   public Optional<IInputInteraction> beginInput(Screen screen, UserInput userInput, IInternalKeyMappings keyBindings) {
      if (!userInput.is(keyBindings.getLeftClick())) {
         return Optional.empty();
      }

      double mouseX = userInput.getMouseX();
      double mouseY = userInput.getMouseY();
      if (!this.ingredientGrid.isMouseOver(mouseX, mouseY)) {
         return Optional.empty();
      }

      Minecraft minecraft = Minecraft.getInstance();
      if (!this.shouldDeleteItemOnClick(minecraft, mouseX, mouseY)) {
         return Optional.empty();
      }

      LocalPlayer player = minecraft.player;
      if (player == null) {
         return Optional.empty();
      }

      ItemStack itemStack = player.containerMenu.getCarried();
      return itemStack.isEmpty()
         ? Optional.empty()
         : Optional.of(
            new InputAction(release -> {
                  player.containerMenu.setCarried(ItemStack.EMPTY);
                  if (!(player.containerMenu instanceof ItemPickerMenu)) {
                     this.serverConnection.sendPacketToServer(new PacketDeletePlayerItem(itemStack));
                  }
               }, release -> player.containerMenu.getCarried() == itemStack
                  && this.shouldDeleteItemOnClick(minecraft, release.getMouseX(), release.getMouseY()))
               .within(this.ingredientGrid::isMouseOver)
         );
   }

   public void drawTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      JeiTooltip tooltip = new JeiTooltip();
      tooltip.add(Component.translatable("jei.tooltip.delete.item"));
      tooltip.draw(guiGraphics, mouseX, mouseY);
   }

   public boolean shouldDeleteItemOnClick(Minecraft minecraft, double mouseX, double mouseY) {
      if (this.toggleState.isCheatItemsEnabled() && this.serverConnection.isJeiOnServer()) {
         Player player = minecraft.player;
         if (player == null) {
            return false;
         }

         ItemStack itemStack = player.containerMenu.getCarried();
         if (itemStack.isEmpty()) {
            return false;
         }

         GiveMode giveMode = (GiveMode)this.clientConfig.giveMode().get();
         return giveMode == GiveMode.MOUSE_PICKUP
            ? this.ingredientGrid
               .getIngredientUnderMouse(mouseX, mouseY)
               .findFirst()
               .map(c -> c.getCheatItemStack(this.ingredientManager))
               .map(i -> !ServerCommandUtil.canStack(itemStack, i))
               .orElse(true)
            : true;
      } else {
         return false;
      }
   }
}
