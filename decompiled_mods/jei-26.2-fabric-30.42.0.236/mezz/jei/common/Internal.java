package mezz.jei.common;

import com.google.common.base.Preconditions;
import java.time.Duration;
import java.util.Optional;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.common.config.ClientToggleState;
import mezz.jei.common.config.IClientConfigs;
import mezz.jei.common.config.IClientToggleState;
import mezz.jei.common.gui.textures.Textures;
import mezz.jei.common.input.IInternalKeyMappings;
import mezz.jei.common.network.IConnectionToServer;
import mezz.jei.common.util.DelayedExecutor;
import mezz.jei.common.util.IDelayedExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.Connection;
import net.minecraft.world.item.crafting.RecipeMap;
import org.jspecify.annotations.Nullable;

public final class Internal {
   private static @Nullable Textures textures;
   private static @Nullable IConnectionToServer serverConnection;
   private static @Nullable IInternalKeyMappings keyMappings;
   private static @Nullable IClientToggleState toggleState;
   private static @Nullable IClientConfigs jeiClientConfigs;
   private static @Nullable IJeiRuntime jeiRuntime;
   private static @Nullable Runnable restartJeiRunnable;
   private static Internal.@Nullable ClientRecipes clientRecipes = null;
   private static final JeiFeatures jeiFeatures = new JeiFeatures();
   private static final DelayedExecutor delayedExecutor = new DelayedExecutor(Duration.ofSeconds(10L));

   private Internal() {
   }

   public static Textures getTextures() {
      if (textures == null) {
         Minecraft minecraft = Minecraft.getInstance();
         TextureAtlas guiAtlas = minecraft.getAtlasManager().getAtlasOrThrow(AtlasIds.GUI);
         textures = new Textures(guiAtlas);
      }

      return textures;
   }

   public static IConnectionToServer getServerConnection() {
      Preconditions.checkState(serverConnection != null, "Server Connection has not been created yet.");
      return serverConnection;
   }

   public static void setServerConnection(IConnectionToServer serverConnection) {
      Internal.serverConnection = serverConnection;
   }

   public static IInternalKeyMappings getKeyMappings() {
      Preconditions.checkState(keyMappings != null, "Key Mappings have not been created yet.");
      return keyMappings;
   }

   public static void setKeyMappings(IInternalKeyMappings keyMappings) {
      Internal.keyMappings = keyMappings;
   }

   public static IClientToggleState getClientToggleState() {
      if (toggleState == null) {
         toggleState = new ClientToggleState();
      }

      return toggleState;
   }

   public static IClientConfigs getClientConfigs() {
      Preconditions.checkState(jeiClientConfigs != null, "Jei Client Configs have not been created yet.");
      return jeiClientConfigs;
   }

   public static Optional<IClientConfigs> getOptionalClientConfigs() {
      return Optional.ofNullable(jeiClientConfigs);
   }

   public static void setClientConfigs(IClientConfigs jeiClientConfigs) {
      Internal.jeiClientConfigs = jeiClientConfigs;
   }

   public static void registerRuntimeListenerRemoval(Runnable listenerRemoval) {
      getClientConfigs().registerRuntimeListenerRemoval(listenerRemoval);
   }

   public static JeiFeatures getJeiFeatures() {
      return jeiFeatures;
   }

   public static IDelayedExecutor getDelayedExecutor() {
      return delayedExecutor;
   }

   public static void setRuntime(IJeiRuntime jeiRuntime) {
      Internal.jeiRuntime = jeiRuntime;
   }

   public static IJeiRuntime getJeiRuntime() {
      Preconditions.checkState(jeiRuntime != null, "Jei Runtime has not been created yet.");
      return jeiRuntime;
   }

   public static Optional<IJeiRuntime> getOptionalJeiRuntime() {
      return Optional.ofNullable(jeiRuntime);
   }

   public static void setRestartJeiRunnable(Runnable restartJeiRunnable) {
      Internal.restartJeiRunnable = restartJeiRunnable;
   }

   public static void restartJei() {
      Preconditions.checkState(restartJeiRunnable != null, "JEI restart handler has not been created yet.");
      restartJeiRunnable.run();
   }

   private static @Nullable String getRemoteConnectionId() {
      ClientPacketListener clientPacketListener = Minecraft.getInstance().getConnection();
      if (clientPacketListener != null) {
         Connection connection = clientPacketListener.getConnection();
         if (connection.isConnected()) {
            return connection.getLoggableAddress(true);
         }
      }

      return null;
   }

   public static void setClientSyncedRecipes(RecipeMap clientSyncedRecipes) {
      setClientRecipes(clientSyncedRecipes, true);
   }

   public static void setClientFallbackRecipes(RecipeMap clientRecipes) {
      setClientRecipes(clientRecipes, false);
   }

   public static void clearClientRecipes() {
      clientRecipes = null;
   }

   private static void setClientRecipes(RecipeMap recipes, boolean syncedWithServer) {
      String connectionId = getRemoteConnectionId();
      if (connectionId != null) {
         clientRecipes = new Internal.ClientRecipes(recipes, connectionId, syncedWithServer);
      }
   }

   public static RecipeMap getClientSyncedRecipes() {
      Internal.ClientRecipes clientRecipes = getClientRecipes();
      return clientRecipes != null ? clientRecipes.recipes() : RecipeMap.EMPTY;
   }

   public static boolean hasClientSyncedRecipes() {
      Internal.ClientRecipes clientRecipes = getClientRecipes();
      return clientRecipes != null && clientRecipes.syncedWithServer();
   }

   public static boolean hasClientFallbackRecipes() {
      Internal.ClientRecipes clientRecipes = getClientRecipes();
      return clientRecipes != null && !clientRecipes.syncedWithServer();
   }

   public static boolean hasClientRecipes() {
      return getClientRecipes() != null;
   }

   private static Internal.@Nullable ClientRecipes getClientRecipes() {
      if (clientRecipes != null) {
         String connectionId = getRemoteConnectionId();
         if (clientRecipes.connectionId().equals(connectionId)) {
            return clientRecipes;
         }
      }

      return null;
   }

   public static void onRuntimeStopped() {
      closeRecipeGuiIfOpen();
      if (clientRecipes != null) {
         String connectionId = getRemoteConnectionId();
         if (!clientRecipes.connectionId().equals(connectionId)) {
            clientRecipes = null;
         }
      }

      if (jeiClientConfigs != null) {
         jeiClientConfigs.onRuntimeStopped();
      }

      if (toggleState != null) {
         toggleState.clearListeners();
      }

      if (serverConnection != null) {
         serverConnection.onRuntimeStopped();
      }

      if (jeiRuntime != null) {
         jeiRuntime = null;
      }
   }

   private static void closeRecipeGuiIfOpen() {
      IJeiRuntime jeiRuntime = Internal.jeiRuntime;
      if (jeiRuntime != null) {
         if (jeiRuntime.getRecipesGui() instanceof Screen recipesScreen) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.gui.screen() == recipesScreen) {
               recipesScreen.onClose();
            }
         }
      }
   }

   public static void onClientStopping() {
      onRuntimeStopped();
      restartJeiRunnable = null;
      delayedExecutor.shutdown();
   }

   private record ClientRecipes(RecipeMap recipes, String connectionId, boolean syncedWithServer) {
   }
}
