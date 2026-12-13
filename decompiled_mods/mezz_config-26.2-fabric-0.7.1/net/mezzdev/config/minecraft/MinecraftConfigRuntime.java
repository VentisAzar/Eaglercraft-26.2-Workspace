package net.mezzdev.config.minecraft;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import net.mezzdev.config.server.ServerConfigRuntime;
import net.mezzdev.config.util.ErrorUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

public final class MinecraftConfigRuntime {
   @Nullable
   private static volatile MinecraftConfigRuntime.Sender sender;

   private MinecraftConfigRuntime() {
   }

   public static void setSender(MinecraftConfigRuntime.Sender sender) {
      MinecraftConfigRuntime.sender = ErrorUtil.checkNotNull(sender, "sender");
   }

   public static void onServerStarted(MinecraftServer server) {
      ServerConfigRuntime.onServerStarted(new MinecraftConfigRuntime.ServerAdapter(server));
   }

   public static void onPlayerJoin(ServerPlayer player) {
      ServerConfigRuntime.onPlayerJoin(new MinecraftConfigRuntime.PlayerAdapter(player));
   }

   private record PlayerAdapter(ServerPlayer player) implements ServerConfigRuntime.Player {
      @Override
      public String getName() {
         return this.player.getName().getString();
      }

      @Override
      public boolean sendIdentity(UUID serverId) {
         MinecraftConfigRuntime.Sender current = MinecraftConfigRuntime.sender;
         return current != null && current.sendIdentity(this.player, serverId);
      }

      @Override
      public boolean sendSync(byte[] data) {
         MinecraftConfigRuntime.Sender current = MinecraftConfigRuntime.sender;
         return current != null && current.sendSync(this.player, data);
      }
   }

   public interface Sender {
      boolean sendIdentity(ServerPlayer var1, UUID var2);

      boolean sendSync(ServerPlayer var1, byte[] var2);
   }

   private record ServerAdapter(MinecraftServer server) implements ServerConfigRuntime.Server {
      @Override
      public Path getWorldRoot() {
         return this.server.getWorldPath(LevelResource.ROOT);
      }

      @Override
      public void execute(Runnable task) {
         this.server.execute(task);
      }

      public List<MinecraftConfigRuntime.PlayerAdapter> getPlayers() {
         return this.server.getPlayerList().getPlayers().stream().map(MinecraftConfigRuntime.PlayerAdapter::new).toList();
      }
   }
}
