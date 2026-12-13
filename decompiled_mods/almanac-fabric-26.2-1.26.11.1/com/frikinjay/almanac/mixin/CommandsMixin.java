package com.frikinjay.almanac.mixin;

import com.frikinjay.almanac.CommonClass;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.Commands.CommandSelection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Commands.class)
public class CommandsMixin {
   @Shadow
   @Final
   private CommandDispatcher<CommandSourceStack> dispatcher;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void almanac$registerCommands(CommandSelection commandSelection, CommandBuildContext commandBuildContext, CallbackInfo ci) {
      CommonClass.registerCommands(this.dispatcher);
   }
}
