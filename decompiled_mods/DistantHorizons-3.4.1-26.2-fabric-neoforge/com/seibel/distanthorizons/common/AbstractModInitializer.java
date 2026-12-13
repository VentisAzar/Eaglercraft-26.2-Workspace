package com.seibel.distanthorizons.common;

import com.mojang.brigadier.CommandDispatcher;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingEngine;
import com.seibel.distanthorizons.api.enums.config.quickOptions.EDhApiThreadPreset;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTransparency;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiAfterDhInitEvent;
import com.seibel.distanthorizons.api.methods.events.abstractEvents.DhApiBeforeDhInitEvent;
import com.seibel.distanthorizons.common.commands.CommandInitializer;
import com.seibel.distanthorizons.common.wrappers.DependencySetup;
import com.seibel.distanthorizons.common.wrappers.gui.DhDebugScreenEntry;
import com.seibel.distanthorizons.common.wrappers.gui.NativeDialogUtil;
import com.seibel.distanthorizons.common.wrappers.minecraft.AbstractMinecraftSharedWrapper;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftClientWrapper;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftServerWrapper;
import com.seibel.distanthorizons.core.Initializer;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.ConfigHandler;
import com.seibel.distanthorizons.core.config.eventHandlers.presets.ThreadPresetConfigEventHandler;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.jar.ModJarInfo;
import com.seibel.distanthorizons.core.jar.updater.SelfUpdater;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.renderer.DebugWireframeHandler;
import com.seibel.distanthorizons.core.render.renderer.StubDebugWireframeHandler;
import com.seibel.distanthorizons.core.wrapperInterfaces.IVersionConstants;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftClientWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IC2meAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IModAccessor;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IModChecker;
import com.seibel.distanthorizons.coreapi.ModInfo;
import com.seibel.distanthorizons.coreapi.DependencyInjection.ApiEventInjector;
import com.seibel.distanthorizons.coreapi.util.MathUtil;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;

public abstract class AbstractModInitializer {
   protected static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private CommandInitializer commandInitializer;

   protected abstract void createInitialSharedBindings();

   protected abstract void createInitialClientBindings();

   protected abstract AbstractModInitializer.IEventProxy createClientProxy();

   protected abstract AbstractModInitializer.IEventProxy createServerProxy(boolean var1);

   protected abstract void initializeModCompat();

   protected abstract void subscribeRegisterCommandsEvent(Consumer<CommandDispatcher<CommandSourceStack>> var1);

   protected abstract void subscribeClientStartedEvent(Runnable var1);

   protected abstract void subscribeServerStartingEvent(Consumer<MinecraftServer> var1);

   protected abstract void runDelayedSetup();

   public void onInitializeClient() {
      DependencySetup.INSTANCE.createClientBindings();
      this.createInitialClientBindings();
      LOGGER.info("Initializing Distant Horizons client, firing DhApiBeforeDhInitEvent...");
      ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeDhInitEvent.class, null);
      this.startup();
      this.logBuildInfo();
      this.createClientProxy().registerEvents();
      this.createServerProxy(false).registerEvents();
      this.initializeModCompat();
      this.initConfig();
      logIncompatibilityWarnings();
      setDisabledDhConfigBasedOnMods();
      setUnsupportedConfigsBasedOnMcVersion();
      Initializer.postConfigInit();
      LOGGER.info("Distant Horizons client Initialized.");
      DhDebugScreenEntry.register();
      this.subscribeClientStartedEvent(this::postInit);
      this.subscribeClientStartedEvent(this::postClientInit);
   }

   public void onInitializeServer() {
      DependencySetup.INSTANCE.createServerBindings();
      LOGGER.info("Initializing Distant Horizons server, firing DhApiBeforeDhInitEvent event...");
      ApiEventInjector.INSTANCE.fireAllEvents(DhApiBeforeDhInitEvent.class, null);
      this.startup();
      this.logBuildInfo();
      ThreadPresetConfigEventHandler.INSTANCE.toString();
      this.createServerProxy(true).registerEvents();
      this.initializeModCompat();
      LOGGER.info("Distant Horizons server Initialized, adding event subscribers...");
      this.commandInitializer = new CommandInitializer();
      this.subscribeRegisterCommandsEvent(dispatcher -> this.commandInitializer.initCommands(dispatcher));
      this.subscribeServerStartingEvent(server -> {
         MinecraftServerWrapper.INSTANCE.dedicatedServer = (DedicatedServer)server;
         this.initConfig();
         setUnsupportedConfigsBasedOnMcVersion();
         Initializer.postConfigInit();
         this.postInit();
         this.postServerInit();
         this.commandInitializer.onServerReady();
         this.checkForUpdates();
         String serverFolderPath = server.getServerDirectory() + "";
         LOGGER.info("Distant Horizons server Initialized at " + serverFolderPath);
      });
   }

   private void startup() {
      DependencySetup.INSTANCE.createSharedBindings();
      Initializer.preConfigInit();
      this.createInitialSharedBindings();
   }

   private void logBuildInfo() {
      LOGGER.info("Distant Horizons, Version: 3.4.1");
      if (ModInfo.IS_DEV_BUILD) {
         LOGGER.info("DH Branch: " + ModJarInfo.Git_Branch);
         LOGGER.info("DH Commit: " + ModJarInfo.Git_Commit);
         LOGGER.info("DH Jar Build Source: " + ModJarInfo.Build_Source);
      }
   }

   protected <T extends IModAccessor> void tryCreateModCompatAccessor(String[] modIdArray, Class<? super T> accessorClass, Supplier<T> accessorConstructor) {
      IModChecker modChecker = SingletonInjector.INSTANCE.get(IModChecker.class);
      if (modChecker.isModLoaded(modIdArray)) {
         ModAccessorInjector.INSTANCE.bind((Class<? extends IModAccessor>)accessorClass, accessorConstructor.get());
      } else {
         LOGGER.debug("Skipping mod compatibility accessor for: [" + String.join(", ", modIdArray) + "]");
      }
   }

   protected <T extends IModAccessor> void tryCreateModCompatAccessor(String modId, Class<? super T> accessorClass, Supplier<T> accessorConstructor) {
      IModChecker modChecker = SingletonInjector.INSTANCE.get(IModChecker.class);
      if (modChecker.isModLoaded(modId)) {
         ModAccessorInjector.INSTANCE.bind((Class<? extends IModAccessor>)accessorClass, accessorConstructor.get());
      } else {
         LOGGER.debug("Skipping mod compatibility accessor for: [" + modId + "]");
      }
   }

   protected <T extends IModAccessor> void addModCompatAccessor(Class<? super T> accessorClass, Supplier<T> accessorConstructor) {
      ModAccessorInjector.INSTANCE.bind((Class<? extends IModAccessor>)accessorClass, accessorConstructor.get());
   }

   private void initConfig() {
      ConfigHandler.tryRunFirstTimeSetup();
      Config.completeDelayedSetup();
      DhLogger.runDelayedConfigSetup();
   }

   private void checkForUpdates() {
      if (Config.Client.Advanced.AutoUpdater.enableAutoUpdater.get()) {
         if (Config.Client.Advanced.AutoUpdater.enableSilentUpdates.get()) {
            LOGGER.info("Silent updates are not allowed for dedicated servers; force disabling.");
            Config.Client.Advanced.AutoUpdater.enableSilentUpdates.set(false);
         }

         SelfUpdater.onStart();
      }
   }

   private void postInit() {
      LOGGER.info("Running Delayed setup...");
      this.runDelayedSetup();
      if (ConfigHandler.INSTANCE == null) {
         throw new IllegalStateException("Config was not initialized. Make sure to call LodCommonMain.initConfig() before calling this method.");
      }

      LOGGER.info("Delayed setup complete, firing DhApiAfterDhInitEvent event...");
      ApiEventInjector.INSTANCE.fireAllEvents(DhApiAfterDhInitEvent.class, null);
   }

   private void postClientInit() {
      CompletableFuture<Void> future = new CompletableFuture<>();
      Thread dhSetupThread = new Thread(() -> {
         try {
            DependencySetup.INSTANCE.setRenderingApiBindingsFromConfigAsync().thenApply(errorMessage -> {
               if (errorMessage != null) {
                  Exception e = new Exception(errorMessage);
                  onRenderApiBindingError(e);
               }

               return null;
            });
         } catch (Exception e) {
            onRenderApiBindingError(e);
            future.completeExceptionally(e);
         } finally {
            future.complete(null);
         }
      });
      dhSetupThread.setName("DH-PostClientInit Thread");
      dhSetupThread.start();
      future.join();
   }

   private static void onRenderApiBindingError(Exception e) {
      LOGGER.fatal(e.getMessage());
      NativeDialogUtil.showDialog("Distant Horizons", e.getMessage(), "ok", "error");
      MinecraftClientWrapper.INSTANCE.crashMinecraft(e.getMessage(), e);
   }

   private void postServerInit() {
      SingletonInjector.INSTANCE.bind(DebugWireframeHandler.class, new StubDebugWireframeHandler());
   }

   private static void logIncompatibilityWarnings() {
      boolean showChatWarnings = Config.Common.Logging.Warning.showModCompatibilityWarningsOnStartup.get();
      IModChecker modChecker = SingletonInjector.INSTANCE.get(IModChecker.class);
      IVersionConstants versionConstants = SingletonInjector.INSTANCE.get(IVersionConstants.class);
      String startingString = "Partially Incompatible Distant Horizons mod detected: ";
      if (modChecker.isModLoaded("alexscaves")) {
         if (showChatWarnings) {
            String message = "§6Distant Horizons: Alex's Cave detected.§rYou may have to change Alex's config for DH to render. ";
            ClientApi.INSTANCE.queueSlowChatMessage(message);
         }

         LOGGER.warn(startingString + "[Alex's Caves] may require some config changes in order to render Distant Horizons correctly.");
      }

      if (modChecker.isModLoaded("wwoo")) {
         String wwooWarning = "LODs generated by DH may have grid lines between sections. Disabling either WWOO or DH's distant generator will fix the problem.";
         if (showChatWarnings) {
            String message = "§6Distant Horizons: WWOO detected.§r\n" + wwooWarning;
            ClientApi.INSTANCE.queueSlowChatMessage(message);
         }

         LOGGER.warn(startingString + "[WWOO] " + wwooWarning);
      }

      boolean chunkyPresent = false;

      try {
         Class.forName("org.popcraft.chunky.api.ChunkyAPI");
         chunkyPresent = true;
      } catch (ClassNotFoundException var12) {
      }

      if (chunkyPresent) {
         String chunkyWarning = "Chunky can cause DH LODs to have holes since Chunky can generate chunks faster than DH can process them. \nUsing DH's distant generator instead of chunky or increasing DH's CPU thread count can resolve the issue.";
         if (showChatWarnings) {
            String message = "§6Distant Horizons: Chunky detected.§r\n" + chunkyWarning;
            ClientApi.INSTANCE.queueSlowChatMessage(message);
         }

         LOGGER.warn(startingString + "[Chunky] " + chunkyWarning);
         Config.Common.LodBuilding.disableUnchangedChunkCheck.setApiValue(true, "Distant Horizons / Chunky");
      }

      IIrisAccessor iris = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);
      if (iris != null && !iris.supportsMultiBackend() && versionConstants.getOpenGlRenderingEngineSupported()) {
         EDhApiRenderingEngine renderEngine = Config.Client.Advanced.Graphics.Experimental.renderingEngine.get();
         if (renderEngine == EDhApiRenderingEngine.BLAZE_3D) {
            String irisUnsupportedMessage = "Iris doesn't support DH when using the ["
               + EDhApiRenderingEngine.BLAZE_3D
               + "] rendering engine, this will need to be fixed on Iris end. As a temporary fix please change the rendering engine to ["
               + EDhApiRenderingEngine.OPEN_GL
               + "] or ["
               + EDhApiRenderingEngine.AUTO
               + "] in the DH config file.";
            LOGGER.fatal(irisUnsupportedMessage);
            NativeDialogUtil.showDialog("Distant Horizons", irisUnsupportedMessage, "ok", "error");
            IMinecraftClientWrapper mc = SingletonInjector.INSTANCE.get(IMinecraftClientWrapper.class);
            String errorMessage = "loading Distant Horizons. " + irisUnsupportedMessage;
            String exceptionError = "Distant Horizons conditional mod config Exception";
            mc.crashMinecraft(errorMessage, new Exception(exceptionError));
         } else if (renderEngine == EDhApiRenderingEngine.AUTO) {
            Config.Client.Advanced.Graphics.Experimental.renderingEngine.setApiValue(EDhApiRenderingEngine.OPEN_GL, "Distant Horizons / Iris");
            EDhApiRenderingEngine recommendedEngine = versionConstants.getDefaultRenderingEngine();
            if (recommendedEngine != EDhApiRenderingEngine.OPEN_GL) {
               LOGGER.warn("Changing Distant Horizons' rendering engine to [" + EDhApiRenderingEngine.OPEN_GL + "] to allow for Iris rendering.");
            }
         }
      }

      IC2meAccessor c2me = ModAccessorInjector.INSTANCE.get(IC2meAccessor.class);
      if (c2me != null) {
         int numberOfC2meThreads = 0;
         Set<Thread> threads = Thread.getAllStackTraces().keySet();

         for (Thread thread : threads) {
            if (thread.getName().toLowerCase().contains("c2me-worker")) {
               numberOfC2meThreads++;
            }
         }

         if (numberOfC2meThreads == 0) {
            for (Thread thread : threads) {
               if (thread.getName().toLowerCase().contains("c2me")) {
                  numberOfC2meThreads++;
               }
            }
         }

         int maxCpuThreadCount = Runtime.getRuntime().availableProcessors();
         int estimatedC2meThreadCount = Math.max(maxCpuThreadCount / 2, 1);
         int newDhThreadCount = MathUtil.clamp(estimatedC2meThreadCount, numberOfC2meThreads, maxCpuThreadCount);
         LOGGER.info(
            "Found [" + numberOfC2meThreads + "] C2ME threads. DH needs to use at least the same number of threads as C2ME to prevent issues with Chunky."
         );
         if (chunkyPresent) {
            Config.Common.MultiThreading.numberOfThreads.setApiValue(newDhThreadCount, "Chunky");
            Config.Common.MultiThreading.threadRunTimeRatio.setApiValue(1.0, "Chunky");
            Config.Client.threadPresetSetting.setApiValue(EDhApiThreadPreset.CUSTOM, "Chunky");
            LOGGER.info("Set DH thread count to: [" + newDhThreadCount + "] to match C2ME.");
         }
      }
   }

   private static void setUnsupportedConfigsBasedOnMcVersion() {
      AbstractMinecraftSharedWrapper.supportsSurfaceGeneration = true;
   }

   private static void setDisabledDhConfigBasedOnMods() {
      IIrisAccessor irisAccessor = ModAccessorInjector.INSTANCE.get(IIrisAccessor.class);
      if (irisAccessor != null) {
         Config.Client.Advanced.Graphics.Quality.transparency.setApiValue(EDhApiTransparency.COMPLETE, "Distant Horizons / Iris");
      }
   }

   public interface IEventProxy {
      void registerEvents();
   }
}
