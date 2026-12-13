package mezz.jei.fabric.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import de.siphalor.amecs.key_modifiers.api.AmecsKeyMappingWithKeyModifiers;
import de.siphalor.amecs.key_modifiers.api.AmecsKeyModifierCombination;
import de.siphalor.amecs.key_modifiers.api.AmecsKeyModifiersApi;
import mezz.jei.common.input.keys.JeiKeyConflictContext;
import mezz.jei.common.input.keys.JeiKeyModifier;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;

public class AmecsKeyMappingWithContext extends AmecsKeyMappingWithKeyModifiers implements ContextAwareKeyMapping {
   private final JeiKeyConflictContext context;

   public AmecsKeyMappingWithContext(
      String id, Type type, int code, Category category, AmecsKeyModifierCombination defaultModifiers, JeiKeyConflictContext context
   ) {
      super(id, type, code, category, defaultModifiers);
      this.context = context;
   }

   public boolean same(KeyMapping binding) {
      return !(binding instanceof AmecsKeyMappingWithContext other)
         ? super.same(binding)
         : this.key.equals(KeyMappingHelper.getBoundKeyOf(other)) && (this.context.conflicts(other.context) || other.context.conflicts(this.context));
   }

   public void setKey(Key key) {
      super.setKey(key);
      if (key.equals(InputConstants.UNKNOWN)) {
         AmecsKeyModifiersApi.getBoundModifiers(this).unset();
      }
   }

   @Override
   public boolean isContextActive() {
      return this.context.isActive();
   }

   @Override
   public boolean isActiveAndMatches(Key key) {
      return this.isActiveAndMatches(key, false);
   }

   public boolean isActiveAndMatchesAllowingExtraModifiers(Key key) {
      return this.isActiveAndMatches(key, true);
   }

   private boolean isActiveAndMatches(Key key, boolean allowExtraModifiers) {
      if (this.isUnbound()) {
         return false;
      }

      if (!KeyMappingHelper.getBoundKeyOf(this).equals(key)) {
         return false;
      }

      if (!this.context.isActive()) {
         return false;
      }

      AmecsKeyModifierCombination combination = AmecsKeyModifiersApi.getBoundModifiers(this);

      for (JeiKeyModifier jeiKeyModifier : AmecsHelper.getJeiModifiers(combination)) {
         if ((!allowExtraModifiers || jeiKeyModifier != JeiKeyModifier.NONE) && !jeiKeyModifier.isActive(this.context)) {
            return false;
         }
      }

      return true;
   }
}
