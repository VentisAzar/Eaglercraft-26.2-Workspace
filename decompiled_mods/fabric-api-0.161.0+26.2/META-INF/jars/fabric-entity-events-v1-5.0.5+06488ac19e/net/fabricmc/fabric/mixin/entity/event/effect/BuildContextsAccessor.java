package net.fabricmc.fabric.mixin.entity.event.effect;

import com.mojang.brigadier.context.ContextChain;
import net.minecraft.commands.execution.tasks.BuildContexts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BuildContexts.class)
public interface BuildContextsAccessor<S> {
   @Accessor
   ContextChain<S> getCommand();
}
