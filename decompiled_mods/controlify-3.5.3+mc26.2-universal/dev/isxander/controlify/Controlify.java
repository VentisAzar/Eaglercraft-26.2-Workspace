package dev.isxander.controlify;

import com.mojang.blaze3d.Blaze3D;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.bind.ControlifyBindApi;
import dev.isxander.controlify.api.contextual.ContextualDomainRegistry;
import dev.isxander.controlify.api.entrypoint.InitContext;
import dev.isxander.controlify.api.entrypoint.PreInitContext;
import dev.isxander.controlify.api.event.ControlifyEvents;
import dev.isxander.controlify.bindings.BindContext;
import dev.isxander.controlify.bindings.ControlifyBindApiImpl;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.bindings.RadialIconManager;
import dev.isxander.controlify.bindings.defaults.DefaultBindManager;
import dev.isxander.controlify.compatibility.ControlifyCompat;
import dev.isxander.controlify.config.ConfigManager;
import dev.isxander.controlify.config.dto.profile.defaults.DefaultConfigManager;
import dev.isxander.controlify.config.settings.device.DeviceSettings;
import dev.isxander.controlify.config.settings.profile.ProfileSettings;
import dev.isxander.controlify.contextual.ContextualDomains;
import dev.isxander.controlify.contextual.RuleSetManager;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controller.dualsense.TriggerEffectManager;
import dev.isxander.controlify.controller.id.ControllerTypeManager;
import dev.isxander.controlify.controller.input.ControllerState;
import dev.isxander.controlify.controller.input.ControllerStateView;
import dev.isxander.controlify.controller.input.InputComponent;
import dev.isxander.controlify.controller.rumble.RumbleComponent;
import dev.isxander.controlify.controllermanager.ControllerManager;
import dev.isxander.controlify.controllermanager.SDLControllerManager;
import dev.isxander.controlify.debug.DebugProperties;
import dev.isxander.controlify.driver.sdl.SDLNativesLoader;
import dev.isxander.controlify.driver.steamdeck.SteamDeckMode;
import dev.isxander.controlify.driver.steamdeck.SteamDeckUtil;
import dev.isxander.controlify.font.InputFontMapper;
import dev.isxander.controlify.gui.guide.InGameButtonGuide;
import dev.isxander.controlify.gui.screen.AskToMapControllerScreen;
import dev.isxander.controlify.gui.screen.BluetoothWarningScreen;
import dev.isxander.controlify.gui.screen.DontInterruptScreen;
import dev.isxander.controlify.gui.screen.SteamDeckAlerts;
import dev.isxander.controlify.ingame.ControllerPlayerMovement;
import dev.isxander.controlify.ingame.InGameInputHandler;
import dev.isxander.controlify.mixins.feature.virtualmouse.MouseHandlerAccessor;
import dev.isxander.controlify.platform.client.PlatformClientUtil;
import dev.isxander.controlify.platform.main.PlatformMainUtil;
import dev.isxander.controlify.platform.network.SidedNetworkApi;
import dev.isxander.controlify.rumble.RumbleManager;
import dev.isxander.controlify.screenop.ScreenProcessorProvider;
import dev.isxander.controlify.screenop.keyboard.KeyboardLayoutManager;
import dev.isxander.controlify.server.ControlifyHandshake;
import dev.isxander.controlify.server.ServerPolicies;
import dev.isxander.controlify.server.ServerPolicy;
import dev.isxander.controlify.server.packets.EntityVibrationPacket;
import dev.isxander.controlify.server.packets.OriginVibrationPacket;
import dev.isxander.controlify.server.packets.ServerPolicyPacket;
import dev.isxander.controlify.server.packets.VibrationPacket;
import dev.isxander.controlify.sound.ControlifyClientSounds;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.ControllerSetupWizard;
import dev.isxander.controlify.utils.ControllerUtils;
import dev.isxander.controlify.utils.CursorUtils;
import dev.isxander.controlify.utils.DebugDump;
import dev.isxander.controlify.utils.DebugLog;
import dev.isxander.controlify.utils.InitialScreenRegistryDuck;
import dev.isxander.controlify.utils.MinecraftUtil;
import dev.isxander.controlify.virtualmouse.VirtualMouseHandler;
import dev.isxander.controlify.wireless.LowBatteryNotifier;
import dev.isxander.sdl.Sdl;
import dev.isxander.yacl3.gui.YACLScreen;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.MixinEnvironment;

public class Controlify implements ControlifyApi {
   private static Controlify instance = null;
   private Minecraft minecraft = null;
   private ControllerManager controllerManager;
   private ControllerEntity currentController = null;
   private InputMode currentInputMode = InputMode.KEYBOARD_MOUSE;
   @Nullable
   private InGameInputHandler inGameInputHandler;
   @Nullable
   public InGameButtonGuide inGameButtonGuide;
   private VirtualMouseHandler virtualMouseHandler;
   private InputFontMapper inputFontMapper;
   private DefaultBindManager defaultBindManager;
   private DefaultConfigManager defaultConfigManager;
   private ControllerTypeManager controllerTypeManager;
   private KeyboardLayoutManager keyboardLayoutManager;
   private TriggerEffectManager triggerEffectManager;
   private Set<BindContext> thisTickContexts;
   private ConfigManager config;
   private final Queue<ControllerSetupWizard> setupWizards = new ArrayDeque<>();
   private ControllerSetupWizard currentSetupWizard = null;
   private boolean hasDiscoveredControllers = false;
   private int consecutiveInputSwitches = 0;
   private double lastInputSwitchTime = 0.0;
   private int showMouseTicks = 0;
   private boolean mouseUsedThisTick = false;

   public void preInitialiseControlify() {
      DebugProperties.printProperties();
      CUtil.LOGGER.log("Pre-initializing Controlify...");
      if (DebugProperties.MIXIN_AUDIT) {
         MixinEnvironment.getCurrentEnvironment().audit();
      }

      this.config = new ConfigManager(PlatformMainUtil.getConfigDir());
      PlatformClientUtil.registerClientStopping(var1 -> this.config.close());
      this.inputFontMapper = new InputFontMapper();
      this.defaultBindManager = new DefaultBindManager();
      this.defaultConfigManager = new DefaultConfigManager();
      this.controllerTypeManager = new ControllerTypeManager();
      this.keyboardLayoutManager = new KeyboardLayoutManager();
      PlatformClientUtil.registerAssetReloadListener(this.inputFontMapper);
      PlatformClientUtil.registerAssetReloadListener(this.defaultBindManager);
      PlatformClientUtil.registerAssetReloadListener(this.defaultConfigManager);
      PlatformClientUtil.registerAssetReloadListener(this.controllerTypeManager);
      PlatformClientUtil.registerAssetReloadListener(this.keyboardLayoutManager);
      PlatformClientUtil.registerAssetReloadListener(RadialIconManager.INSTANCE);
      PlatformClientUtil.registerAssetReloadListener(RuleSetManager.GUIDE_RULES);
      PlatformClientUtil.registerAssetReloadListener(RuleSetManager.TRIGGER_EFFECT_RULES);
      ContextualDomains.touch();
      this.registerBuiltinPack("legacy_console");
      ControlifyClientSounds.init();
      ControlifyHandshake.setupOnClient();
      SidedNetworkApi.S2C()
         .listenForPacket(
            VibrationPacket.CHANNEL,
            packet -> {
               if (this.config().getSettings().globalSettings().allowServerRumble) {
                  this.getCurrentController()
                     .flatMap(ControllerEntity::rumble)
                     .ifPresent(rumble -> rumble.rumbleManager().play(packet.source(), packet.createEffect()));
               }
            }
         );
      SidedNetworkApi.S2C()
         .listenForPacket(
            OriginVibrationPacket.CHANNEL,
            packet -> {
               if (this.config().getSettings().globalSettings().allowServerRumble) {
                  this.getCurrentController()
                     .flatMap(ControllerEntity::rumble)
                     .ifPresent(rumble -> rumble.rumbleManager().play(packet.source(), packet.createEffect()));
               }
            }
         );
      SidedNetworkApi.S2C()
         .listenForPacket(
            EntityVibrationPacket.CHANNEL,
            packet -> {
               if (this.config().getSettings().globalSettings().allowServerRumble) {
                  this.getCurrentController()
                     .flatMap(ControllerEntity::rumble)
                     .ifPresent(rumble -> rumble.rumbleManager().play(packet.source(), packet.createEffect()));
               }
            }
         );
      SidedNetworkApi.S2C().listenForPacket(ServerPolicyPacket.CHANNEL, packet -> {
         CUtil.LOGGER.log("Connected server specified '{}' policy is {}.", packet.id(), packet.allowed() ? "ALLOWED" : "DISALLOWED");
         ServerPolicies policy = ServerPolicies.getById(packet.id());
         if (policy == null) {
            CUtil.LOGGER.warn("Connected server specified unknown '{}' policy; ignoring it.", packet.id());
         } else {
            policy.set(ServerPolicy.fromBoolean(packet.allowed()));
         }
      });
      PlatformClientUtil.registerClientDisconnected(var0 -> {
         DebugLog.log("Disconnected from server, resetting server policies");
         ServerPolicies.unsetAll();
      });
      PlatformClientUtil.registerClientTagsUpdated(var0 -> {
         ContextualDomains.INSTANCE.invalidateResolvedFactGraphs();
         RuleSetManager.GUIDE_RULES.invalidateResolvedRuleEngines();
         RuleSetManager.TRIGGER_EFFECT_RULES.invalidateResolvedRuleEngines();
      });
      PlatformClientUtil.addHudLayer(
         CUtil.rl("button_guide"),
         (graphics, deltaTracker) -> this.inGameButtonGuide()
            .ifPresent(guide -> guide.extractRenderState(graphics, deltaTracker.getGameTimeDeltaPartialTick(false)))
      );
      PlatformMainUtil.applyToControlifyEntrypoint(entrypoint -> {
         try {
            entrypoint.onControlifyPreInit(new PreInitContext() {
               @Override
               public ControlifyBindApi bindings() {
                  return ControlifyBindApiImpl.INSTANCE;
               }

               @Override
               public ContextualDomainRegistry contextualDomains() {
                  return ContextualDomains.INSTANCE;
               }
            });
         } catch (Throwable e) {
            CUtil.LOGGER.error("Failed to run `onControlifyPreInit` on Controlify entrypoint: {}", entrypoint.getClass().getName(), e);
         }
      });
   }

   private void registerBuiltinPack(String id) {
      PlatformClientUtil.registerBuiltinResourcePack(CUtil.rl(id), Component.translatable("controlify.extra_pack." + id + ".name"));
   }

   public void initializeControlify() {
      CUtil.LOGGER.log("Initializing Controlify...");
      this.minecraft = Minecraft.getInstance();
      this.config().loadOrDefault();
      this.inGameInputHandler = null;
      this.virtualMouseHandler = new VirtualMouseHandler();
      this.triggerEffectManager = new TriggerEffectManager();
      ControlifyEvents.CONTROLLER_CONNECTED.register(event -> this.onControllerAdded(event.controller(), event.hotplugged()));
      ControlifyEvents.CONTROLLER_DISCONNECTED.register(event -> this.onControllerRemoved(event.controller()));
      ControlifyBindings.registerModdedBindings();
      PlatformClientUtil.registerPostScreenRender(
         (screen, graphics, mouseX, mouseY, tickDelta) -> ControlifyApi.get().getCurrentController().ifPresent(controller -> {
            this.virtualMouseHandler().renderVirtualMouse(graphics);
            ScreenProcessorProvider.provide(screen).render(controller, graphics, tickDelta);
         })
      );

      try {
         Sdl sdl = SDLNativesLoader.load();
         this.controllerManager = new SDLControllerManager(sdl, CUtil.LOGGER);
      } catch (Throwable throwable) {
         CUtil.LOGGER.error("Failed to initialize controller manager", throwable);
         return;
      }

      PlatformClientUtil.registerClientTickStarted(this::tick);
      ControlifyCompat.init();
      ControlifyBindApiImpl.INSTANCE.lock();
      this.discoverControllers();
      if (DebugProperties.INIT_DUMP) {
         CUtil.LOGGER.log("\n{}", DebugDump.dumpDebug());
      }

      if (this.config().getSettings().globalSettings().useEnhancedSteamDeckDriver) {
         this.doSteamDeckChecks();
      }

      PlatformMainUtil.applyToControlifyEntrypoint(entrypoint -> {
         try {
            entrypoint.onControlifyInit(new InitContext() {
               @Override
               public ControlifyApi controlify() {
                  return Controlify.this;
               }
            });
         } catch (Throwable e) {
            CUtil.LOGGER.error("Failed to run `onControlifyInit` on Controlify entrypoint: {}", entrypoint.getClass().getName(), e);
         }
      });
   }

   private void doSteamDeckChecks() {
      CUtil.LOGGER.log("Steam Deck state: {}", SteamDeckUtil.DECK_MODE);
      if (SteamDeckUtil.IS_STEAM_DECK || DebugProperties.STEAM_DECK_CUSTOM_CEF_URL != null) {
         boolean connectedToCef = SteamDeckUtil.getDeckInstance().isPresent();
         if (!connectedToCef) {
            CUtil.LOGGER.error("Controlify could not connect to CEF debugger instance. Decky is probably not installed.");
            InitialScreenRegistryDuck.registerInitialScreen(SteamDeckAlerts::createDeckyRequiredWarning);
         }

         if (SteamDeckUtil.DECK_MODE == SteamDeckMode.DESKTOP_MODE) {
            CUtil.LOGGER.warn("Controlify is running in SteamOS desktop mode.");
            InitialScreenRegistryDuck.registerInitialScreen(SteamDeckAlerts::createDesktopModeWarning);
         }

         if (connectedToCef && SteamDeckUtil.DECK_MODE == SteamDeckMode.GAMING_MODE) {
            CUtil.LOGGER.log("Steam Deck is in gaming mode and Controlify has successfully connected to CEF.");
         }
      }
   }

   public void discoverControllers() {
      if (this.hasDiscoveredControllers) {
         CUtil.LOGGER.warn("Attempted to discover controllers twice!");
      } else {
         this.hasDiscoveredControllers = true;
         DebugLog.log("Discovering and initializing controllers...");
         this.controllerManager.discoverControllers();
         if (this.controllerManager.getConnectedControllers().isEmpty()) {
            CUtil.LOGGER.log("No controllers found.");
         }

         this.applyControllerSelection(false);
         this.config().saveIfDirty();
         PlatformMainUtil.applyToControlifyEntrypoint(entrypoint -> {
            try {
               entrypoint.onControllersDiscovered(this);
            } catch (Throwable e) {
               CUtil.LOGGER.error("Failed to run `onControllersDiscovered` on Controlify entrypoint: {}", entrypoint.getClass().getName(), e);
            }
         });
      }
   }

   private void onControllerAdded(ControllerEntity controller, boolean hotplugged) {
      ControllerSetupWizard wizard = new ControllerSetupWizard();
      DeviceSettings rememberedDevice = this.config().getSettings().getOrCreateDeviceSettings(controller.uid());
      rememberedDevice.name = controller.name();
      rememberedDevice.lastSeen = System.currentTimeMillis();
      rememberedDevice.controllerType = controller.info().type().namespace();
      this.config().markDirty();
      String selectedUid = this.config().getActiveProfile().controllerUid;
      if (selectedUid == null || selectedUid.equals(controller.uid())) {
         this.setCurrentController(controller, true);
      }

      wizard.addStage(() -> {
         Optional<InputComponent> inputOpt = controller.input();
         if (!inputOpt.isPresent()) {
            return false;
         }

         InputComponent input = inputOpt.get();
         DeviceSettings deviceSettings = this.config().getSettings().getOrCreateDeviceSettings(controller.uid());
         return !input.isDefinitelyGamepad() && deviceSettings.mapping == null;
      }, nextScreen -> new AskToMapControllerScreen(controller, nextScreen));
      wizard.addStage(
         () -> controller.dualSense().isPresent() && controller.bluetooth().map(bt -> !bt.settings().dontShowWarning).orElse(false),
         nextScreen -> new BluetoothWarningScreen(controller.bluetooth().orElseThrow(), nextScreen)
      );
      if (hotplugged) {
         MinecraftUtil.sendToast(
            Component.translatable("controlify.toast.controller_connected.title"),
            Component.translatable("controlify.toast.controller_connected.description", new Object[]{controller.name()}),
            false
         );
      }

      if (hotplugged) {
         this.config().saveIfDirty();
      }

      this.setupWizards.add(wizard);
   }

   private void onControllerRemoved(ControllerEntity controller) {
      if (this.getCurrentController().isPresent() && this.getCurrentController().get().equals(controller)) {
         if (this.config().getActiveProfile().controllerUid == null) {
            this.selectFirstConnectedController();
         } else {
            this.setCurrentController(null, true);
         }
      }

      MinecraftUtil.sendToast(
         Component.translatable("controlify.toast.controller_disconnected.title"),
         Component.translatable("controlify.toast.controller_disconnected.description", new Object[]{controller.name()}),
         false
      );
   }

   private void selectFirstConnectedController() {
      Optional<ControllerEntity> firstController = this.controllerManager.getConnectedControllers().stream().findFirst();
      this.setCurrentController(firstController.orElse(null), true);
   }

   public void tick(Minecraft client) {
      if (MinecraftUtil.getOverlay() == null) {
         if (this.currentSetupWizard != null && this.currentSetupWizard.isDone()) {
            this.currentSetupWizard = null;
         }

         if (!this.setupWizards.isEmpty() && !(MinecraftUtil.getScreen() instanceof DontInterruptScreen)) {
            this.currentSetupWizard = this.setupWizards.poll();
            MinecraftUtil.setScreen(this.currentSetupWizard.start(MinecraftUtil.getScreen()));
         }
      }

      boolean outOfFocus = !this.config().getSettings().globalSettings().outOfFocusInput && !client.isWindowActive();
      this.thisTickContexts = BindContext.CONTEXTS
         .values()
         .stream()
         .filter(ctx -> ctx.isApplicable().apply(this.minecraft))
         .collect(Collectors.toUnmodifiableSet());
      this.controllerManager.tick(outOfFocus);
      if (this.minecraft.mouseHandler.isMouseGrabbed()) {
         this.showMouseTicks = 0;
      }

      if (this.currentInputMode() == InputMode.MIXED && this.showMouseTicks > 0) {
         this.showMouseTicks--;
         if (this.showMouseTicks == 0) {
            this.restoreVirtualCursor();
         }
      }

      LowBatteryNotifier.tick();
      this.getCurrentController()
         .ifPresent(
            currentController -> ControllerUtils.wrapControllerError(
               () -> this.tickActiveController(currentController, outOfFocus), "Ticking current controller", currentController
            )
         );

      for (ControllerEntity controller : this.controllerManager.getConnectedControllers()) {
         if (!controller.equals(this.getCurrentController().orElse(null))) {
            ControllerUtils.wrapControllerError(() -> this.tickInactiveController(controller), "Ticking inactive controller", controller);
         }
      }

      this.mouseUsedThisTick = false;
   }

   private void tickActiveController(ControllerEntity controller, boolean outOfFocus) {
      InputComponent input = controller.input().orElseThrow();
      ControllerStateView state = input.stateNow();
      Optional<RumbleManager> rumbleManager = controller.rumble().map(RumbleComponent::rumbleManager);
      boolean isPaused = this.minecraft.isPaused() || MinecraftUtil.getScreen() instanceof PauseScreen;
      boolean isConfigScreen = MinecraftUtil.getScreen() instanceof YACLScreen;
      rumbleManager.ifPresent(rumble -> rumble.setSilent(outOfFocus || isPaused && !isConfigScreen || this.currentInputMode() == InputMode.KEYBOARD_MOUSE));
      if (outOfFocus) {
         state = ControllerState.EMPTY;
      } else {
         rumbleManager.ifPresent(RumbleManager::tick);
      }

      boolean controllerInputSuppressed = outOfFocus || this.currentInputMode() == InputMode.KEYBOARD_MOUSE;
      this.triggerEffectManager().tick(this.minecraft, controller);
      this.triggerEffectManager().applyTriggerEffects(controller, controllerInputSuppressed);
      if (state.isGivingInput()) {
         this.minecraft.getFramerateLimitTracker().onInputReceived();
         if (!this.currentInputMode().isController()) {
            this.setInputMode(this.config().getSettings().globalSettings().mixedInput ? InputMode.MIXED : InputMode.CONTROLLER);
            return;
         }
      }

      if (this.showMouseTicks > 0 && !this.mouseUsedThisTick && state.isGivingInput()) {
         this.endTemporaryCursor();
      }

      if (this.consecutiveInputSwitches > 100) {
         CUtil.LOGGER.warn("Controlify detected current controller to be constantly giving input and has been disabled.");
         MinecraftUtil.sendToast(
            Component.translatable("controlify.toast.faulty_input.title"), Component.translatable("controlify.toast.faulty_input.description"), true
         );
         this.setCurrentController(null, true);
         this.consecutiveInputSwitches = 0;
      } else {
         if (this.minecraft.level != null) {
            this.inGameInputHandler().ifPresent(InGameInputHandler::inputTick);
         }

         if (this.currentInputMode().isController()) {
            if (MinecraftUtil.getScreen() != null) {
               ScreenProcessorProvider.provide(MinecraftUtil.getScreen()).onControllerUpdate(controller);
            }

            ControlifyEvents.ACTIVE_CONTROLLER_TICKED.invoke(new ControlifyEvents.ControllerStateUpdate(controller));
         }
      }
   }

   private void tickInactiveController(ControllerEntity controller) {
      if (this.config().getActiveProfile().controllerUid == null) {
         InputComponent input = controller.input().orElseThrow();
         ControllerStateView state = input.stateNow();
         boolean thisControllerGivingInput = state.isGivingInput();
         boolean activeControllerGivingInput = this.getCurrentController().map(c -> c.input().orElseThrow().stateNow().isGivingInput()).orElse(false);
         if (thisControllerGivingInput && !activeControllerGivingInput) {
            this.setCurrentController(controller, true);
         }
      }
   }

   public void applyControllerSelection(boolean changeInputMode) {
      String selectedUid = this.config().getActiveProfile().controllerUid;
      Optional<ControllerEntity> selected = this.controllerManager == null
         ? Optional.empty()
         : this.controllerManager
            .getConnectedControllers()
            .stream()
            .filter(controller -> selectedUid == null || selectedUid.equals(controller.uid()))
            .findFirst();
      this.setCurrentController(selected.orElse(null), changeInputMode);
   }

   public boolean switchProfile(int profileIndex, boolean remember) throws IOException {
      if (!this.config().switchProfile(profileIndex, remember)) {
         return false;
      }

      ProfileSettings profile = this.config().getActiveProfile();
      if (this.controllerManager != null) {
         this.controllerManager.getConnectedControllers().forEach(controller -> controller.setSettings(profile));
      }

      this.applyControllerSelection(true);
      this.setupForController(this.currentInputMode.isController() ? this.currentController : null);
      return true;
   }

   public ConfigManager config() {
      return this.config;
   }

   @NotNull
   @Override
   public Optional<ControllerEntity> getCurrentController() {
      return Optional.ofNullable(this.currentController);
   }

   public void setCurrentController(@Nullable ControllerEntity controller, boolean changeInputMode) {
      if (this.currentController != controller) {
         this.currentController = controller;
         boolean changedInputMode = false;
         if (controller == null) {
            changedInputMode = this.setInputMode(InputMode.KEYBOARD_MOUSE);
            DebugLog.log("Cleared current controller.");
         } else {
            changedInputMode = this.setInputMode(this.config().getSettings().globalSettings().mixedInput ? InputMode.MIXED : InputMode.CONTROLLER);
            DebugLog.log("Updated current controller to {}({})", controller.name(), controller.uid());
         }

         if (!changedInputMode) {
            this.setupForController(controller);
         }
      }
   }

   @Override
   public boolean setInputMode(@NotNull InputMode newInputMode) {
      if (this.currentInputMode == newInputMode) {
         return false;
      }

      if (newInputMode.isController() && this.getCurrentController().isEmpty()) {
         DebugLog.log("Attempted to switch to controller input mode with no current controller set.");
         return false;
      }

      this.currentInputMode = newInputMode;
      if (Blaze3D.getTime() - this.lastInputSwitchTime < 20.0) {
         this.consecutiveInputSwitches++;
      } else {
         this.consecutiveInputSwitches = 0;
      }

      this.lastInputSwitchTime = Blaze3D.getTime();
      if (!this.minecraft.mouseHandler.isMouseGrabbed()) {
         if (newInputMode == InputMode.KEYBOARD_MOUSE && this.virtualMouseHandler().isVirtualMouseEnabled()) {
            this.moveCursorToVirtualMouse();
         }

         this.hideMouse(newInputMode.isController(), true);
      }

      this.setupForController(this.currentInputMode.isController() ? this.currentController : null);
      KeyMapping.resetToggleKeys();
      if (this.currentInputMode.isController() && this.minecraft.getCurrentServer() != null) {
         this.notifyNewServer(this.minecraft.getCurrentServer());
      }

      if (MinecraftUtil.getScreen() != null) {
         ScreenProcessorProvider.provide(MinecraftUtil.getScreen()).onInputModeChanged(newInputMode);
      }

      ControlifyEvents.INPUT_MODE_CHANGED.invoke(new ControlifyEvents.InputModeChanged(newInputMode));
      return true;
   }

   private void setupForController(@Nullable ControllerEntity controller) {
      ControllerPlayerMovement.updatePlayerInput(this.minecraft.player);
      if (controller == null) {
         this.inGameInputHandler = null;
         this.inGameButtonGuide = null;
      } else {
         this.inGameInputHandler = new InGameInputHandler(controller);
         this.inGameButtonGuide = new InGameButtonGuide(controller, this.minecraft);
         controller.input().ifPresent(input -> {
            input.rawStateNow().clearState();
            input.rawStateThen().clearState();
         });
      }
   }

   public Optional<ControllerManager> getControllerManager() {
      return Optional.ofNullable(this.controllerManager);
   }

   public Optional<InGameInputHandler> inGameInputHandler() {
      return Optional.ofNullable(this.inGameInputHandler);
   }

   public Optional<InGameButtonGuide> inGameButtonGuide() {
      return Optional.ofNullable(this.inGameButtonGuide);
   }

   public VirtualMouseHandler virtualMouseHandler() {
      return this.virtualMouseHandler;
   }

   @NotNull
   @Override
   public InputMode currentInputMode() {
      return this.currentInputMode;
   }

   public void hideMouse(boolean hide, boolean moveMouse) {
      CursorUtils.setVisibility(this.minecraft.getWindow(), !hide);
      if (MinecraftUtil.getScreen() != null) {
         MouseHandlerAccessor mouseHandlerAccessor = (MouseHandlerAccessor)this.minecraft.mouseHandler;
         if (hide && !this.virtualMouseHandler().isVirtualMouseEnabled() && !this.virtualMouseHandler().requiresVirtualMouse() && moveMouse) {
            long handle = this.minecraft.getWindow().handle();
            mouseHandlerAccessor.controlify$invokeOnMove(handle, -50.0, -50.0);
         }
      }
   }

   public void showCursorTemporarily() {
      if (this.currentInputMode() == InputMode.MIXED && !this.minecraft.mouseHandler.isMouseGrabbed()) {
         this.mouseUsedThisTick = true;
         if (this.virtualMouseHandler().isVirtualMouseEnabled()) {
            this.moveCursorToVirtualMouse();
            this.virtualMouseHandler().disableVirtualMouse();
         }

         this.hideMouse(false, false);
         this.showMouseTicks = 40;
      }
   }

   private void moveCursorToVirtualMouse() {
      CursorUtils.setPosition(this.minecraft.getWindow(), this.virtualMouseHandler().getCurrentX(0.0F), this.virtualMouseHandler().getCurrentY(0.0F));
   }

   public void endTemporaryCursor() {
      if (this.currentInputMode() == InputMode.MIXED && this.showMouseTicks > 0) {
         this.showMouseTicks = 0;
         this.restoreVirtualCursor();
      }
   }

   private void restoreVirtualCursor() {
      this.hideMouse(true, false);
      if (this.virtualMouseHandler().requiresVirtualMouse()) {
         this.virtualMouseHandler().enableVirtualMouse();
      }
   }

   public InputFontMapper inputFontMapper() {
      return this.inputFontMapper;
   }

   public DefaultBindManager defaultBindManager() {
      return this.defaultBindManager;
   }

   public DefaultConfigManager defaultConfigManager() {
      return this.defaultConfigManager;
   }

   public ControllerTypeManager controllerTypeManager() {
      return this.controllerTypeManager;
   }

   public KeyboardLayoutManager keyboardLayoutManager() {
      return this.keyboardLayoutManager;
   }

   public TriggerEffectManager triggerEffectManager() {
      return this.triggerEffectManager;
   }

   public Set<BindContext> thisTickBindContexts() {
      return this.thisTickContexts;
   }

   public void notifyNewServer(ServerData data) {
      if (this.currentInputMode().isController()) {
         if (this.config().getSettings().globalSettings().seenServers.add(data.ip)) {
            MinecraftUtil.sendToast(
               Component.translatable("controlify.toast.new_server.title"),
               Component.translatable("controlify.toast.new_server.description", new Object[]{data.name}),
               true
            );
            this.config().saveSafely();
         }
      }
   }

   public static Controlify instance() {
      if (instance == null) {
         instance = new Controlify();
      }

      return instance;
   }
}
