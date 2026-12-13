package team.creative.creativecore.common.gui.control.timeline;

import team.creative.creativecore.common.gui.control.parent.GuiColumn;

public class GuiTimelineHeader extends GuiColumn.GuiColumnHeader {
   public final GuiTimeline timeline;

   public GuiTimelineHeader(GuiTimeline timeline) {
      super(timeline.getParent());
      this.timeline = timeline;
      this.setExpandableX();
   }
}
