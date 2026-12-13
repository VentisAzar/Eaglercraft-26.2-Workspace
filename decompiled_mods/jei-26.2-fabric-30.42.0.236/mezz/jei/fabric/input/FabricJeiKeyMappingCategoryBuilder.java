package mezz.jei.fabric.input;

import mezz.jei.common.input.keys.IJeiKeyMappingBuilder;
import mezz.jei.common.input.keys.IJeiKeyMappingCategoryBuilder;
import net.minecraft.client.KeyMapping.Category;

public class FabricJeiKeyMappingCategoryBuilder implements IJeiKeyMappingCategoryBuilder {
   private final Category category;

   public FabricJeiKeyMappingCategoryBuilder(Category category) {
      this.category = category;
   }

   @Override
   public IJeiKeyMappingBuilder createMapping(String description) {
      return FabricAmecsSupport.isEnabled()
         ? new AmecsJeiKeyMappingBuilder(this.category, description)
         : new FabricJeiKeyMappingBuilder(this.category, description);
   }
}
