package me.fzzyhmstrs.fzzy_config.screen.widget.internal

import java.util.EnumMap
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.navigation.ScreenDirection

public interface Neighbor : GuiEventListener {
   public val neighbor: EnumMap<ScreenDirection, Neighbor>

   public open fun setNeighbor(direction: ScreenDirection, neighbor: Neighbor?) {
      if (neighbor == null) {
         this.neighbor.remove(direction)
      } else {
         this.neighbor.put(direction, neighbor)
      }
   }

   public open fun getNeighbor(direction: ScreenDirection): Neighbor? {
      return this.neighbor.get(direction)
   }
}
