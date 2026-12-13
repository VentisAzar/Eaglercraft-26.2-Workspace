package mezz.jei.common.input.keys;

import com.mojang.blaze3d.platform.InputConstants.Key;
import mezz.jei.api.runtime.IJeiKeyMapping;

public interface IJeiKeyMappingWithExtraModifiers extends IJeiKeyMapping {
   boolean isActiveAndMatchesAllowingExtraModifiers(Key var1);
}
