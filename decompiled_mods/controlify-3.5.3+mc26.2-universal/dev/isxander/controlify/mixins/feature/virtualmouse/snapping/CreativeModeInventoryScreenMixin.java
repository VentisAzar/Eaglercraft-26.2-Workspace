package dev.isxander.controlify.mixins.feature.virtualmouse.snapping;

import dev.isxander.controlify.api.vmousesnapping.SnapPoint;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab.Row;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin extends AbstractContainerScreenMixin<ItemPickerMenu> {
   @Shadow
   private float scrollOffs;
   @Shadow
   private EditBox searchBox;

   @Shadow
   protected abstract int getTabX(CreativeModeTab group);

   @Shadow
   protected abstract boolean canScroll();

   @Override
   public void controlify$collectSnapPoints(Consumer<SnapPoint> consumer) {
      super.controlify$collectSnapPoints(consumer);

      for (CreativeModeTab tab : CreativeModeTabs.tabs()) {
         boolean topRow = tab.row() == Row.TOP;
         int x = this.leftPos + this.getTabX(tab);
         int y = this.topPos + (topRow ? -28 : this.imageHeight - 4);
         consumer.accept(new SnapPoint(new Vector2i(x + 13, y + 16), 18));
      }

      if (this.canScroll()) {
         int scrollTop = this.topPos + 18;
         int scrollBottom = scrollTop + 112;
         consumer.accept(new SnapPoint(new Vector2i(this.leftPos + 175 + 6, scrollTop + (int)((scrollBottom - scrollTop - 17) * this.scrollOffs) + 7), 15));
      }

      if (this.searchBox.isVisible()) {
         consumer.accept(
            new SnapPoint(
               new Vector2i(this.searchBox.getX() + this.searchBox.getWidth() / 2, this.searchBox.getY() + this.searchBox.getHeight() / 2),
               this.searchBox.getHeight() + 2
            )
         );
      }
   }
}
