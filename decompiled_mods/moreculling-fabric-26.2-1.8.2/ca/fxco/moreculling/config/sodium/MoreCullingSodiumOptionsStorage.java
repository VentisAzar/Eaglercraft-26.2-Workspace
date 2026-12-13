package ca.fxco.moreculling.config.sodium;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.config.MoreCullingConfig;
import ca.fxco.moreculling.config.option.LeavesCullingMode;
import me.shedaniel.autoconfig.AutoConfig;

public class MoreCullingSodiumOptionsStorage {
   public MoreCullingConfig getData() {
      return MoreCulling.CONFIG;
   }

   public void save() {
      AutoConfig.getConfigHolder(MoreCullingConfig.class).save();
   }

   public void setSignTextCulling(boolean value) {
      this.getData().signTextCulling = value;
   }

   public boolean getSignTextCulling() {
      return this.getData().signTextCulling;
   }

   public void setRainCulling(boolean value) {
      this.getData().rainCulling = value;
   }

   public boolean getRainCulling() {
      return this.getData().rainCulling;
   }

   public void setIncludeMangroveRoots(boolean value) {
      this.getData().includeMangroveRoots = value;
   }

   public boolean getIncludeMangroveRoots() {
      return this.getData().includeMangroveRoots;
   }

   public void setEndGatewayCulling(boolean value) {
      this.getData().endGatewayCulling = value;
   }

   public boolean getEndGatewayCulling() {
      return this.getData().endGatewayCulling;
   }

   public void setUseBlockStateCulling(boolean value) {
      this.getData().useBlockStateCulling = value;
   }

   public boolean getUseBlockStateCulling() {
      return this.getData().useBlockStateCulling;
   }

   public void setLeavesCullingAmount(int value) {
      this.getData().leavesCullingAmount = value;
   }

   public int getLeavesCullingAmount() {
      return this.getData().leavesCullingAmount;
   }

   public void setLeavesCullingMode(LeavesCullingMode value) {
      this.getData().leavesCullingMode = value;
   }

   public LeavesCullingMode getLeavesCullingMode() {
      return this.getData().leavesCullingMode;
   }
}
