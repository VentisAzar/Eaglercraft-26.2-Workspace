package mezz.jei.fabric.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import de.siphalor.amecs.key_modifiers.api.AmecsKeyModifierCombination;
import mezz.jei.common.input.keys.IJeiKeyMappingBuilder;
import mezz.jei.common.input.keys.IJeiKeyMappingInternal;
import mezz.jei.common.input.keys.JeiKeyModifier;
import net.minecraft.client.KeyMapping.Category;

public class AmecsJeiKeyMappingBuilder extends FabricJeiKeyMappingBuilder {
   private final AmecsKeyModifierCombination combination = new AmecsKeyModifierCombination();

   public AmecsJeiKeyMappingBuilder(Category category, String description) {
      super(category, description);
   }

   @Override
   public IJeiKeyMappingBuilder setModifier(JeiKeyModifier modifier) {
      AmecsHelper.setJeiModifier(this.combination, modifier);
      return this;
   }

   @Override
   protected IJeiKeyMappingInternal buildMouse(int mouseButton) {
      AmecsKeyMappingWithContext keyMapping = new AmecsKeyMappingWithContext(
         this.description, Type.MOUSE, mouseButton, this.category, this.combination, this.context
      );
      return new AmecsJeiKeyMapping(keyMapping);
   }

   @Override
   public IJeiKeyMappingInternal buildKeyboardKey(int key) {
      AmecsKeyMappingWithContext keyMapping = new AmecsKeyMappingWithContext(this.description, Type.KEYSYM, key, this.category, this.combination, this.context);
      return new AmecsJeiKeyMapping(keyMapping);
   }
}
