package mezz.jei.gui.plugins;

import java.util.Optional;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.gui.handlers.IScreenHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.chat.JeiChatItemLinkHover;
import mezz.jei.common.chat.JeiChatItemLinks;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jspecify.annotations.Nullable;

public class ChatScreenHandler implements IScreenHandler<ChatScreen> {
   private final IIngredientManager ingredientManager;

   public ChatScreenHandler(IIngredientManager ingredientManager) {
      this.ingredientManager = ingredientManager;
   }

   public @Nullable IGuiProperties apply(ChatScreen chatScreen) {
      return null;
   }

   public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(
      IClickableIngredientFactory factory, ChatScreen chatScreen, double mouseX, double mouseY
   ) {
      return JeiChatItemLinkHover.getHoveredText(chatScreen, mouseX, mouseY)
         .flatMap(
            hoveredText -> this.getIngredient(hoveredText.style())
               .flatMap(typedIngredient -> factory.createBuilder((ITypedIngredient<?>)typedIngredient).buildWithArea(hoveredText.area()))
         );
   }

   private Optional<ITypedIngredient<?>> getIngredient(Style style) {
      return this.getJeiChatLinkIngredient(style).or(() -> this.getVanillaChatItemIngredient(style));
   }

   private Optional<ITypedIngredient<?>> getJeiChatLinkIngredient(Style style) {
      return JeiChatItemLinkHover.getIngredientLink(style).flatMap(link -> JeiChatItemLinks.resolveTypedIngredient(link, this.ingredientManager));
   }

   private Optional<ITypedIngredient<ItemStack>> getVanillaChatItemIngredient(Style style) {
      if (style.getHoverEvent() instanceof ShowItem var3) {
         ShowItem var10000 = var3;

         try {
            var8 = var10000.item();
         } catch (Throwable var6) {
            throw new MatchException(var6.toString(), var6);
         }

         ItemStackTemplate itemStack = var8;
         ItemStackTemplate item = itemStack;
         ItemStack itemStackx = item.create();
         return this.ingredientManager.createTypedIngredient(VanillaTypes.ITEM_STACK, itemStackx, false);
      } else {
         return Optional.empty();
      }
   }
}
