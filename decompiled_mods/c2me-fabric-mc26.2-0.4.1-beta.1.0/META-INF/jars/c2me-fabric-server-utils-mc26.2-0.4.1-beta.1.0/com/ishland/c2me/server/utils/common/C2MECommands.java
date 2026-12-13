package com.ishland.c2me.server.utils.common;

import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.ishland.c2me.notickvd.ModuleEntryPoint;
import com.ishland.c2me.notickvd.common.ChunkLevelManagerExtension;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerChunkCache;

public class C2MECommands {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("c2me")
                  .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)))
               .then(((LiteralArgumentBuilder)Commands.literal("notick").requires(unused -> ModuleEntryPoint.enabled)).executes(C2MECommands::noTickCommand)))
            .then(Commands.literal("debug").requires(unused -> FabricLoader.getInstance().isDevelopmentEnvironment()))
      );
   }

   private static int noTickCommand(CommandContext<CommandSourceStack> ctx) {
      ServerChunkCache chunkManager = ((CommandSourceStack)ctx.getSource()).getLevel().getLevel().getChunkSource();
      DistanceManager ticketManager = ((IThreadedAnvilChunkStorage)chunkManager.chunkMap).getLevelManager();
      long noTickPendingTicketUpdates = ((ChunkLevelManagerExtension)ticketManager).c2me$getPendingLoadsCount();
      ((CommandSourceStack)ctx.getSource())
         .sendSuccess(() -> Component.nullToEmpty(String.format("No-tick chunk pending chunk loads: %d", noTickPendingTicketUpdates)), true);
      return 0;
   }
}
