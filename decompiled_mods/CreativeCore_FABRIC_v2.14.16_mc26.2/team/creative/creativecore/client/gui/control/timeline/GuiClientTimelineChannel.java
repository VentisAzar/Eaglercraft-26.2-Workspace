package team.creative.creativecore.client.gui.control.timeline;

import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import team.creative.creativecore.client.gui.GuiClientControl;
import team.creative.creativecore.client.gui.GuiClientParent;
import team.creative.creativecore.client.gui.GuiControlRect;
import team.creative.creativecore.common.gui.control.timeline.GuiTimelineChannel;
import team.creative.creativecore.common.gui.control.timeline.GuiTimelineKey;
import team.creative.creativecore.common.gui.style.ControlFormatting;

public class GuiClientTimelineChannel<T extends GuiTimelineChannel<K>, K> extends GuiClientParent<T> implements GuiTimelineChannel.GuiTimelineChannelDist<K> {
   private GuiTimelineKey<T> dragged;

   public GuiClientTimelineChannel(T control) {
      super(control);
   }

   public GuiClientTimeline timeline() {
      return (GuiClientTimeline)this.control.timeline.dist();
   }

   @Override
   public void keyInitialFlow(GuiTimelineKey<K> key) {
      GuiControlRect rect = ((GuiClientControl)key.dist()).rect;
      rect.setWidth(rect.getPreferredWidth(0), 0);
      rect.flowX();
      rect.setHeight(rect.getPreferredHeight(0), 0);
      rect.flowY();
      rect.setY((int)Math.ceil(this.rect.getContentHeight() / 2.0 - rect.getHeight() / 2.0));
   }

   @Override
   public void dragKey(GuiTimelineKey key) {
      this.dragged = key;
   }

   @Override
   public void flowX(int width, int preferred) {
      for (GuiClientControl control : this.controls()) {
         control.rect.setWidth(control.rect.getPreferredWidth(0), 0);
         control.rect.flowX();
      }

      this.control.timeline.adjustKeysPositionX();
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return ControlFormatting.NESTED;
   }

   @Override
   public double getOffsetX() {
      return -this.timeline().scrolledX();
   }

   @Override
   public void mouseMoved(double x, double y) {
      if (this.dragged != null) {
         int tick = Math.max(0, this.timeline().getTimeAt(x));
         if (this.dragged.channel.isSpaceFor(this.dragged, tick)) {
            this.dragged.tick = tick;
            this.control.timeline.adjustKeyPositionX(this.dragged);
         }
      }

      super.mouseMoved(x, y);
   }

   @Override
   public void mouseReleased(double x, double y, MouseButtonInfo info) {
      if (this.dragged != null) {
         this.dragged.channel.movedKey(this.dragged);
         this.dragged = null;
      }

      super.mouseReleased(x, y, info);
   }

   @Override
   public boolean mouseScrolled(double x, double y, double delta) {
      this.timeline().scrolled(this.rect.getWidth(), x, delta);
      return true;
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      boolean result = super.mouseClicked(x, y, info);
      if (!result && info.button() == 1) {
         int time = this.timeline().getTimeAt(x);
         if (this.control.isSpaceFor(null, time)) {
            GuiTimelineKey<K> key = this.control.addKey(time, this.control.getValueAt(time));
            if (key != null) {
               this.control.select(key);
               this.playSound(SoundEvents.ITEM_FRAME_ADD_ITEM, 0.1F, 0.6F);
            }
         }

         return true;
      } else {
         return result;
      }
   }
}
