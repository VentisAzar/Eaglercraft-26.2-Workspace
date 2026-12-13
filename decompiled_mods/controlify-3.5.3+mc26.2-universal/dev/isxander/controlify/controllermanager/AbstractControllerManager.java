package dev.isxander.controlify.controllermanager;

import com.google.common.collect.ImmutableList;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.event.ControlifyEvents;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.driver.steamdeck.SteamDeckUtil;
import dev.isxander.controlify.hid.ControllerHIDInfo;
import dev.isxander.controlify.hid.HIDDevice;
import dev.isxander.controlify.hid.HIDID;
import dev.isxander.controlify.utils.ControllerUtils;
import dev.isxander.controlify.utils.log.ControlifyLogger;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceProvider;

public abstract class AbstractControllerManager implements ControllerManager {
   protected final Controlify controlify;
   protected final Minecraft minecraft;
   protected final Map<UniqueControllerID, ControllerEntity> controllersByJid = new Object2ObjectOpenHashMap();
   protected final Map<String, ControllerEntity> controllersByUid = new Object2ObjectOpenHashMap();
   protected final Map<String, ControllerHIDInfo> hidInfoByUid = new Object2ObjectOpenHashMap();
   protected final ControlifyLogger logger;

   public AbstractControllerManager(ControlifyLogger logger) {
      this.controlify = Controlify.instance();
      this.minecraft = Minecraft.getInstance();
      this.logger = logger.createSubLogger("ControllerManager");
   }

   public Optional<ControllerEntity> tryCreate(UniqueControllerID ucid, ControllerHIDInfo hidInfo) {
      ControlifyLogger controllerLogger = this.logger.createSubLogger("Controller #" + ucid);

      try {
         if (this.controllersByJid.containsKey(ucid)) {
            controllerLogger.warn("Tried to create controller that already is initialised: {}.", ucid);
            return Optional.empty();
         } else if (hidInfo.type().dontLoad()) {
            controllerLogger.debugLog("Preventing load of controller #" + ucid + " because its type prevents loading.");
            return Optional.empty();
         } else if (hidInfo.type().isSteamDeck() && SteamDeckUtil.DECK_MODE.isDesktopMode()) {
            controllerLogger.log("Preventing load of controller #{} because Steam Deck is in desktop mode.", ucid);
            return Optional.empty();
         } else {
            return this.createController(ucid, hidInfo, controllerLogger);
         }
      } catch (Throwable e) {
         controllerLogger.error("Failed to create controller #{}!", e, ucid);
         CrashReport crashReport = CrashReport.forThrowable(e, "Creating controller #" + ucid);
         CrashReportCategory category = crashReport.addCategory("Controller Info");
         category.setDetail("Unique controller ID", ucid);
         category.setDetail("Controller identification", hidInfo.type());
         category.setDetail("HID path", hidInfo.hidDevice().map(HIDDevice::path).orElse("N/A"));
         category.setDetail("System name", Optional.ofNullable(this.getControllerSystemName(ucid)).orElse("N/A"));
         controllerLogger.crashReport(crashReport);
         return Optional.empty();
      }
   }

   protected abstract Optional<ControllerEntity> createController(UniqueControllerID ucid, ControllerHIDInfo hidInfo, ControlifyLogger controllerLogger);

   @Override
   public void tick(boolean outOfFocus) {
      for (ControllerEntity controller : this.controllersByUid.values()) {
         controller.update(outOfFocus);
         ControlifyEvents.CONTROLLER_STATE_UPDATE.invoke(new ControlifyEvents.ControllerStateUpdate(controller));
      }
   }

   protected void onControllerConnected(ControllerEntity controller, boolean hotplug) {
      this.logger.log("Controller connected: {}", ControllerUtils.createControllerString(controller));
      ControlifyEvents.CONTROLLER_CONNECTED.invoke(new ControlifyEvents.ControllerConnected(controller, hotplug, false));
   }

   protected void onControllerRemoved(ControllerEntity controller) {
      this.logger.log("Controller disconnected: {}", ControllerUtils.createControllerString(controller));
      this.closeController(controller.uid());
      ControlifyEvents.CONTROLLER_DISCONNECTED.invoke(new ControlifyEvents.ControllerDisconnected(controller));
   }

   @Override
   public Optional<ControllerEntity> reinitController(ControllerEntity controller, ControllerHIDInfo hidInfo) {
      this.onControllerRemoved(controller);
      Optional<ControllerEntity> newController = this.tryCreate(controller.info().ucid(), hidInfo);
      newController.ifPresent(c -> ControllerUtils.wrapControllerError(() -> this.onControllerConnected(c, true), "Connecting controller", c));
      return newController;
   }

   protected void addController(UniqueControllerID ucid, ControllerEntity controller) {
      this.controllersByUid.put(controller.uid(), controller);
      this.controllersByJid.put(ucid, controller);
   }

   @Override
   public void closeController(String uid) {
      ControllerEntity controller = this.controllersByUid.remove(uid);
      if (controller != null) {
         controller.close();
         this.controllersByJid.remove(controller.info().ucid());
         this.hidInfoByUid.remove(uid);
      }
   }

   @Override
   public List<ControllerEntity> getConnectedControllers() {
      return ImmutableList.copyOf(this.controllersByUid.values());
   }

   @Override
   public boolean isControllerConnected(String uid) {
      return this.controllersByUid.containsKey(uid);
   }

   protected int getControllerCountWithMatchingHID(HIDID hid) {
      return (int)this.controllersByJid.values().stream().filter(c -> c.info().hid().isPresent() && c.info().hid().get().hidid().equals(hid)).count();
   }

   @Override
   public void close() {
      this.controllersByUid.values().forEach(ControllerEntity::close);
   }

   protected abstract void loadGamepadMappings(ResourceProvider resourceProvider);

   protected abstract String getControllerSystemName(UniqueControllerID ucid);
}
