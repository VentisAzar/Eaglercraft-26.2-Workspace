package team.creative.creativecore.common.gui.control.timeline;

public class GuiTimelineChannelDouble extends GuiTimelineChannel<Double> {
   public GuiTimelineChannelDouble(GuiTimeline timeline) {
      super(timeline);
   }

   public Double getValueAt(int time) {
      return 0.0;
   }
}
