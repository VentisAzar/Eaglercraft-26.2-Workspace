package mezz.jei.fabric.input;

import com.mojang.blaze3d.platform.InputConstants.Key;

public interface ContextAwareKeyMapping {
   boolean isContextActive();

   boolean isActiveAndMatches(Key var1);
}
