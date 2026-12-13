package dev.isxander.controlify.mixins.feature.screenop;

import java.util.List;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screen.class)
public interface ScreenAccessor {
   @Invoker("changeFocus")
   void controlify$invokeChangeFocus(ComponentPath path);

   @Invoker("clearFocus")
   void controlify$invokeClearFocus();

   @Invoker("setInitialFocus")
   void invokeSetInitialFocus();

   @Accessor("renderables")
   List<Renderable> controlify$getRenderables();
}
