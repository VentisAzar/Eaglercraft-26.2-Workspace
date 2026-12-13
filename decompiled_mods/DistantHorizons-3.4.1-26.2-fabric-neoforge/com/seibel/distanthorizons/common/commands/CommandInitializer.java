package com.seibel.distanthorizons.common.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.seibel.distanthorizons.core.network.messages.MessageRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.permissions.PermissionCheck.Require;
import org.jetbrains.annotations.Nullable;

public class CommandInitializer {
   private boolean serverReady = false;
   private static final PermissionCheck COMMAND_PERMISSION_CHECK = new Require(Permissions.COMMANDS_OWNER);
   @Nullable
   private CommandDispatcher<CommandSourceStack> commandDispatcher;

   public void onServerReady() {
      this.serverReady = true;
      if (this.commandDispatcher != null) {
         this.initCommands(this.commandDispatcher);
         this.commandDispatcher = null;
      }
   }

   public void initCommands(CommandDispatcher<CommandSourceStack> commandDispatcher) {
      if (!this.serverReady) {
         this.commandDispatcher = commandDispatcher;
      } else {
         LiteralArgumentBuilder<CommandSourceStack> builder = (LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("dh")
            .requires(source -> COMMAND_PERMISSION_CHECK.check(source.permissions()));
         builder.then(new ConfigCommand().buildCommand());
         builder.then(new HelpCommand().buildCommand());
         builder.then(new DebugCommand().buildCommand());
         builder.then(new PregenCommand().buildCommand());
         if (MessageRegistry.DEBUG_CODEC_CRASH_MESSAGE) {
            builder.then(new CrashCommand().buildCommand());
         }

         commandDispatcher.register(builder);
      }
   }
}
