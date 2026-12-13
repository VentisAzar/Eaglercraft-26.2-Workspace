package dev.architectury.event.events.client;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import dev.architectury.impl.TooltipAdditionalContextsImpl;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public interface ClientTooltipEvent {
   Event<ClientTooltipEvent.Item> ITEM = EventFactory.createLoop();
   Event<ClientTooltipEvent.Render> RENDER_PRE = EventFactory.createEventResult();
   Event<ClientTooltipEvent.RenderModifyPosition> RENDER_MODIFY_POSITION = EventFactory.createLoop();

   static ClientTooltipEvent.AdditionalContexts additionalContexts() {
      return TooltipAdditionalContextsImpl.get();
   }

   @NonExtendable
   interface AdditionalContexts {
      @Nullable
      ItemStack getItem();

      void setItem(@Nullable ItemStack var1);
   }

   interface Item {
      void append(ItemStack var1, List<Component> var2, TooltipContext var3, TooltipFlag var4);
   }

   interface PositionContext {
      int getTooltipX();

      void setTooltipX(int var1);

      int getTooltipY();

      void setTooltipY(int var1);
   }

   interface Render {
      EventResult renderTooltip(GuiGraphicsExtractor var1, List<? extends ClientTooltipComponent> var2, int var3, int var4);
   }

   interface RenderModifyPosition {
      void renderTooltip(GuiGraphicsExtractor var1, ClientTooltipEvent.PositionContext var2);
   }
}
