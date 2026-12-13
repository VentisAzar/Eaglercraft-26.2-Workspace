package mezz.jei.fabric.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import mezz.jei.common.input.keys.JeiKeyConflictContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;

public class FabricKeyMapping extends KeyMapping implements ContextAwareKeyMapping {
   protected final JeiKeyConflictContext context;

   public FabricKeyMapping(String description, Type type, int keyCode, Category category, JeiKeyConflictContext context) {
      super(description, type, keyCode, category);
      this.context = context;
   }

   public boolean same(KeyMapping binding) {
      return !(binding instanceof FabricKeyMapping other)
         ? super.same(binding)
         : this.key.equals(KeyMappingHelper.getBoundKeyOf(other)) && (this.context.conflicts(other.context) || other.context.conflicts(this.context));
   }

   @Override
   public boolean isContextActive() {
      return this.context.isActive();
   }

   @Override
   public boolean isActiveAndMatches(Key key) {
      return !this.isUnbound() && KeyMappingHelper.getBoundKeyOf(this).equals(key) && this.context.isActive();
   }
}
