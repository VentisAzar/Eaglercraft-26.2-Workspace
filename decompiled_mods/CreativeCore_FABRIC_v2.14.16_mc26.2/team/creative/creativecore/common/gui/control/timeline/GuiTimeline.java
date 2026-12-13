package team.creative.creativecore.common.gui.control.timeline;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.VAlign;
import team.creative.creativecore.common.gui.control.parent.GuiColumn;
import team.creative.creativecore.common.gui.control.parent.GuiRow;
import team.creative.creativecore.common.gui.control.parent.GuiScrollY;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.event.GuiControlEvent;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.gui.flow.GuiSizeRule;
import team.creative.creativecore.common.gui.style.ControlFormatting;

public class GuiTimeline extends GuiParent {
   public final GuiAnimationHandler handler;
   private final GuiRow header;
   private final List<GuiTimelineChannel> channels = new ArrayList<>();
   private final GuiParent sidebar;
   private final GuiParent channelbar;
   private final GuiScrollY channelParent;
   protected int duration = 100;
   protected int headerHeight = 15;
   protected int channelHeight = 9;
   protected int sidebarWidth = 50;
   private GuiTimelineKey selected;

   public GuiTimeline(IGuiParent parent, GuiAnimationHandler handler) {
      super(parent);
      this.handler = handler;
      this.setAlign(Align.STRETCH);
      this.setVAlign(VAlign.STRETCH);
      this.setFlow(GuiFlow.STACK_Y);
      this.setSpacing(-1);
      this.header = new GuiRow(
         (GuiColumn.GuiColumnHeader)new GuiColumn.GuiColumnHeader(this).setDim(new GuiSizeRule.GuiFixedDimension(this.sidebarWidth)),
         new GuiTimelineHeader(this)
      );
      this.header.setDim(new GuiSizeRule.GuiSizeRules().prefHeight(this.headerHeight).minHeight(this.headerHeight));
      this.header.setSpacing(-1);
      this.add(this.header);
      this.channelParent = new GuiScrollY(this).setScrollWhenCTRL().setHovered().setFormatting(ControlFormatting.TRANSPARENT);
      this.channelParent.setSpacing(-1);
      this.channelParent.setAlign(Align.STRETCH);
      this.channelParent.setFlow(GuiFlow.STACK_X);
      this.add(this.channelParent);
      this.sidebar = new GuiParent(this, GuiFlow.STACK_Y).setAlign(Align.STRETCH);
      this.sidebar.setSpacing(-1);
      this.channelParent.add(this.sidebar);
      this.channelbar = new GuiParent(this, GuiFlow.STACK_Y).setAlign(Align.STRETCH);
      this.channelbar.setSpacing(-1);
      this.channelParent.add(this.channelbar.setExpandableX());
   }

   public Iterable<GuiTimelineChannel> channels() {
      return this.channels;
   }

   public GuiScrollY getChannelParent() {
      return this.channelParent;
   }

   public GuiTimeline.GuiTimelineDist dist() {
      return (GuiTimeline.GuiTimelineDist)super.dist();
   }

   public int getDuration() {
      return this.duration;
   }

   public GuiTimeline setDuration(int duration) {
      this.duration = duration;
      this.raiseEvent(new GuiControlChangedEvent<>(this));
      return this;
   }

   public void selectKey(GuiTimelineKey key) {
      if (this.selected != null) {
         this.selected.setSelected(false);
      }

      this.selected = key;
      this.selected.setSelected(true);
      this.raiseEvent(new GuiTimeline.KeySelectedEvent(key));
   }

   public void deselect() {
      if (this.selected != null) {
         this.selected.setSelected(false);
         this.selected = null;
         this.raiseEvent(new GuiTimeline.NoKeySelectedEvent(this));
      }
   }

   public void adjustKeyPositionX(GuiTimelineKey key) {
      if (this.dist() != null) {
         this.dist().adjustKeyPositionX(key);
      }
   }

   public void adjustKeysPositionX() {
      if (this.dist() != null) {
         this.dist().adjustKeysPositionX();
      }
   }

   public void setSidebarWidth(int sidebarWidth) {
      this.sidebarWidth = sidebarWidth;
      this.sidebar.setDim(sidebarWidth, -1);
   }

   public GuiTimelineChannel addGuiTimelineChannel(MutableComponent title, GuiTimelineChannel channel) {
      GuiColumn left = new GuiColumn.GuiColumnHeader(this);
      left.add(new GuiLabel(this, "title").setDropShadow(false).setDefaultColor(-16777216).setTitle(title.withStyle(ChatFormatting.BOLD)));
      this.sidebar.add(left.setVAlign(VAlign.CENTER).setDim(this.sidebarWidth, this.channelHeight));
      channel.sidebarTitle = left;
      this.channels.add(channel);
      this.channelbar.add(channel.setDim(-1, this.channelHeight));
      return channel;
   }

   public void removeChannel(GuiTimelineChannel channel) {
      this.sidebar.remove(channel.sidebarTitle);
      this.channelbar.remove(channel);
      this.channels.remove(channel);
      this.raiseEvent(new GuiControlChangedEvent<>(this));
   }

   @Override
   public boolean isExpandableX() {
      return this.dist() != null ? this.dist().isExpandableX() : false;
   }

   public interface GuiTimelineDist extends GuiParent.GuiParentDistHandler {
      void afterDurationSet();

      void adjustKeyPositionX(GuiTimelineKey var1);

      void adjustKeysPositionX();
   }

   public static class KeySelectedEvent extends GuiControlEvent<GuiTimelineKey> {
      public KeySelectedEvent(GuiTimelineKey source) {
         super(source);
      }

      @Override
      public boolean cancelable() {
         return false;
      }
   }

   public static class NoKeySelectedEvent extends GuiControlEvent<GuiTimeline> {
      public NoKeySelectedEvent(GuiTimeline timeline) {
         super(timeline);
      }

      @Override
      public boolean cancelable() {
         return false;
      }
   }
}
