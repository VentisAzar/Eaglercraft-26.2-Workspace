package net.fabricmc.fabric.mixin.command;

import java.util.function.Predicate;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions.Modifier;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntitySelectorOptions.class)
public interface EntitySelectorOptionsAccessor {
   @Invoker("register")
   static void callPutOption(String id, Modifier modifier, Predicate<EntitySelectorParser> condition, Component description) {
   }
}
