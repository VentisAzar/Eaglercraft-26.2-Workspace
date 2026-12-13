package mezz.jei.api.gui.inputs;

import com.mojang.blaze3d.platform.InputConstants.Key;
import mezz.jei.api.runtime.IJeiKeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.InputWithModifiers.Modifiers;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IJeiUserInput {
   Key getKey();

   @Modifiers int getModifiers();

   InputWithModifiers getInputWithModifiers();

   boolean isSimulate();

   boolean is(KeyMapping var1);

   boolean is(IJeiKeyMapping var1);
}
