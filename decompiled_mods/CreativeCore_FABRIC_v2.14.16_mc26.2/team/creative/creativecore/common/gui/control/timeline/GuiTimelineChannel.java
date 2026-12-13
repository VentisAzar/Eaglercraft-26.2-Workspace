package team.creative.creativecore.common.gui.control.timeline;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.VAlign;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;

public abstract class GuiTimelineChannel<T> extends GuiParent {
   public final GuiTimeline timeline;
   public GuiControl sidebarTitle;
   private List<GuiTimelineKey<T>> keys = new ArrayList<>();

   public GuiTimelineChannel(GuiTimeline timeline) {
      super(timeline.getParent());
      this.timeline = timeline;
      this.setVAlign(VAlign.CENTER);
   }

   public GuiTimelineChannel.GuiTimelineChannelDist<T> dist() {
      return (GuiTimelineChannel.GuiTimelineChannelDist<T>)super.dist();
   }

   public GuiTimelineChannel<T> setTooltip(List<Component> tooltip) {
      super.setTooltip(tooltip);
      this.sidebarTitle.setTooltip(tooltip);
      return this;
   }

   public GuiTimelineChannel<T> addKeyFixed(int tick, T value) {
      GuiTimelineKey key = this.addKey(tick, value);
      key.modifiable = false;
      return this;
   }

   public GuiTimelineKey<T> addKey(int tick, T value) {
      GuiTimelineKey<T> key = new GuiTimelineKey<>(this, tick, value);
      this.add(key);
      if (this.hasLayer() && this.dist() != null) {
         this.dist().keyInitialFlow(key);
      }

      this.timeline.adjustKeyPositionX(key);

      for (int i = 0; i < this.keys.size(); i++) {
         GuiTimelineKey<T> other = this.keys.get(i);
         if (other.tick == tick) {
            return null;
         }

         if (other.tick > tick) {
            this.keys.add(i, key);
            return key;
         }
      }

      this.keys.add(key);
      this.timeline.raiseEvent(new GuiControlChangedEvent<>(this.timeline));
      return key;
   }

   public void select(GuiTimelineKey<T> key) {
      this.timeline.selectKey(key);
   }

   public void deslect() {
      this.timeline.deselect();
   }

   public void removeChannel() {
      this.timeline.removeChannel(this);
   }

   public void removeKey(GuiTimelineKey<T> key) {
      this.keys.remove(key);
      this.remove(key);
      this.timeline.raiseEvent(new GuiControlChangedEvent<>(this.timeline));
   }

   public void movedKey(GuiTimelineKey<T> key) {
      Collections.sort(this.keys);
      this.timeline.raiseEvent(new GuiControlChangedEvent<>(this.timeline));
   }

   public void dragKey(GuiTimelineKey<T> key) {
      if (key.modifiable && this.dist() != null) {
         this.dist().dragKey(key);
      }
   }

   public boolean isSpaceFor(@Nullable GuiTimelineKey<T> key, int tick) {
      if (tick >= 0 && tick <= this.timeline.duration) {
         for (int i = 0; i < this.keys.size(); i++) {
            int otherTick = this.keys.get(i).tick;
            if (otherTick == tick) {
               return false;
            }

            if (otherTick > tick) {
               return true;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public abstract T getValueAt(int var1);

   public boolean isChannelEmpty() {
      return this.keys.isEmpty();
   }

   public Iterable<GuiTimelineKey<T>> keys() {
      return this.keys;
   }

   public GuiTimelineKey<T> getFirst() {
      return this.keys.isEmpty() ? null : this.keys.getFirst();
   }

   public GuiTimelineKey<T> getLast() {
      return this.keys.isEmpty() ? null : this.keys.getLast();
   }

   public interface GuiTimelineChannelDist<K> extends GuiParent.GuiParentDistHandler {
      void keyInitialFlow(GuiTimelineKey<K> var1);

      void dragKey(GuiTimelineKey<K> var1);
   }
}
