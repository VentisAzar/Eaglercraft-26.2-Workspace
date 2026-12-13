package mezz.jei.common.platform;

import mezz.jei.common.input.UserInput;
import mezz.jei.common.input.keys.IJeiKeyMappingCategoryBuilder;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.world.item.TooltipFlag;

public interface IPlatformInputHelper {
   boolean isActiveAndMatches(KeyMapping var1, UserInput var2);

   IJeiKeyMappingCategoryBuilder createKeyMappingCategoryBuilder(Category var1);

   default TooltipFlag getClientTooltipFlag(TooltipFlag tooltipFlag) {
      return tooltipFlag;
   }

   default TooltipFlag getSearchTooltipFlag(TooltipFlag tooltipFlag) {
      return tooltipFlag;
   }
}
