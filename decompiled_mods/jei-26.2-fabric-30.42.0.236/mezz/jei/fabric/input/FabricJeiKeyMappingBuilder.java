package mezz.jei.fabric.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import mezz.jei.common.input.keys.AbstractJeiKeyMappingBuilder;
import mezz.jei.common.input.keys.IJeiKeyMappingBuilder;
import mezz.jei.common.input.keys.IJeiKeyMappingInternal;
import mezz.jei.common.input.keys.JeiKeyConflictContext;
import mezz.jei.common.input.keys.JeiKeyModifier;
import net.minecraft.client.KeyMapping.Category;

public class FabricJeiKeyMappingBuilder extends AbstractJeiKeyMappingBuilder {
   protected final Category category;
   protected final String description;
   protected JeiKeyConflictContext context = JeiKeyConflictContext.UNIVERSAL;
   private JeiKeyModifier modifier = JeiKeyModifier.NONE;

   public FabricJeiKeyMappingBuilder(Category category, String description) {
      this.category = category;
      this.description = description;
   }

   @Override
   public IJeiKeyMappingBuilder setContext(JeiKeyConflictContext context) {
      this.context = context;
      return this;
   }

   @Override
   public IJeiKeyMappingBuilder setModifier(JeiKeyModifier modifier) {
      this.modifier = modifier;
      return this;
   }

   @Override
   protected IJeiKeyMappingInternal buildMouse(int mouseButton) {
      if (this.hasUnsupportedModifier()) {
         return this.buildKeyboardKey(-1);
      }

      FabricKeyMapping keyMapping = new FabricKeyMapping(this.description, Type.MOUSE, mouseButton, this.category, this.context);
      return new FabricJeiKeyMapping<>(keyMapping);
   }

   @Override
   public IJeiKeyMappingInternal buildKeyboardKey(int key) {
      if (this.hasUnsupportedModifier()) {
         key = -1;
      }

      FabricKeyMapping keyMapping = new FabricKeyMapping(this.description, Type.KEYSYM, key, this.category, this.context);
      return new FabricJeiKeyMapping<>(keyMapping);
   }

   private boolean hasUnsupportedModifier() {
      return this.modifier != JeiKeyModifier.NONE;
   }
}
