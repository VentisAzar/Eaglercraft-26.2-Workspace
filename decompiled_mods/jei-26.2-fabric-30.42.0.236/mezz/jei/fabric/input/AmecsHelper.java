package mezz.jei.fabric.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import de.siphalor.amecs.key_modifiers.api.AmecsKeyModifier;
import de.siphalor.amecs.key_modifiers.api.AmecsKeyModifierCombination;
import de.siphalor.amecs.key_modifiers.api.AmecsKeyModifiers;
import de.siphalor.amecs.key_modifiers.impl.AmecsKeyMappingManager;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.common.input.KeyNameUtil;
import mezz.jei.common.input.keys.JeiKeyModifier;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.network.chat.Component;

public class AmecsHelper {
   public static AmecsKeyModifier COMMAND = new AmecsJeiKeyModifier("jei.key.combo.command", null, 343, 347);
   private static boolean keyMappingManagerLayerInitialized = false;
   private static boolean modifiersInitialized = false;

   public static void initKeyMappingManagerLayer() {
      if (!keyMappingManagerLayerInitialized) {
         keyMappingManagerLayerInitialized = true;
         AmecsKeyMappingManager.prependLayer(new AmecsJeiKeyMappingManagerLayer());
      }
   }

   public static void init() {
      initKeyMappingManagerLayer();
      if (!modifiersInitialized) {
         modifiersInitialized = true;
         AmecsKeyModifiers.register(COMMAND);
      }
   }

   private AmecsHelper() {
   }

   public static void setJeiModifier(AmecsKeyModifierCombination combination, JeiKeyModifier modifier) {
      switch (modifier) {
         case CONTROL:
            combination.set(AmecsKeyModifiers.CONTROL, true);
            break;
         case CONTROL_OR_COMMAND:
            if (InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY) {
               combination.set(COMMAND, true);
            } else {
               combination.set(AmecsKeyModifiers.CONTROL, true);
            }
            break;
         case SHIFT:
            combination.set(AmecsKeyModifiers.SHIFT, true);
            break;
         case ALT:
            combination.set(AmecsKeyModifiers.ALT, true);
            break;
         case NONE:
            combination.unset();
      }
   }

   public static List<JeiKeyModifier> getJeiModifiers(AmecsKeyModifierCombination modifiers) {
      if (modifiers.isUnset()) {
         return List.of(JeiKeyModifier.NONE);
      }

      List<JeiKeyModifier> modifiersList = new ArrayList<>();
      if (modifiers.getAlt()) {
         modifiersList.add(JeiKeyModifier.ALT);
      }

      if (modifiers.getControl()) {
         modifiersList.add(JeiKeyModifier.CONTROL);
      }

      if (modifiers.get(COMMAND)) {
         modifiersList.add(JeiKeyModifier.CONTROL_OR_COMMAND);
      }

      if (modifiers.getShift()) {
         modifiersList.add(JeiKeyModifier.SHIFT);
      }

      return modifiersList;
   }

   public static Component getCombinedName(AmecsKeyModifierCombination modifiers, Key key) {
      Component component = KeyNameUtil.getKeyDisplayName(key);

      for (JeiKeyModifier modifier : getJeiModifiers(modifiers)) {
         component = modifier.getCombinedName(component);
      }

      return component;
   }
}
