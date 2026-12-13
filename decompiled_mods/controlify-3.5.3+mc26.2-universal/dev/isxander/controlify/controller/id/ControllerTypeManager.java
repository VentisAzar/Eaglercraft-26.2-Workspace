package dev.isxander.controlify.controller.id;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.controllermanager.ControllerManager;
import dev.isxander.controlify.hid.ControllerHIDInfo;
import dev.isxander.controlify.hid.HIDDevice;
import dev.isxander.controlify.hid.HIDID;
import dev.isxander.controlify.platform.client.resource.SimpleControlifyReloadListener;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.JsonTreeParser;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;
import org.quiltmc.parsers.json.JsonReader;

public class ControllerTypeManager implements SimpleControlifyReloadListener<ControllerTypeManager.Preparations> {
   private Map<HIDID, ControllerType> typeMap = new HashMap<>();
   public static final Identifier ID = CUtil.rl("controller_type");
   private static final Codec<ControllerTypeManager.ControllerTypeEntry> ENTRY_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.list(HIDID.CODEC)
               .comapFlatMap(list -> list.isEmpty() ? DataResult.error(() -> "At least one HID must be present") : DataResult.success(list), list -> list)
               .fieldOf("hids")
               .forGetter(ControllerTypeManager.ControllerTypeEntry::hid),
            ControllerType.CODEC.forGetter(ControllerTypeManager.ControllerTypeEntry::type)
         )
         .apply(instance, ControllerTypeManager.ControllerTypeEntry::new)
   );

   public ControllerType getControllerType(HIDID hid) {
      return this.typeMap.getOrDefault(hid, ControllerType.DEFAULT);
   }

   public Map<HIDID, ControllerType> getTypeMap() {
      return this.typeMap;
   }

   @Override
   public CompletableFuture<ControllerTypeManager.Preparations> load(ResourceManager manager, Executor executor) {
      return CompletableFuture.<List>supplyAsync(() -> manager.getResourceStack(CUtil.rl("controllers/controller_identification.json5")), executor)
         .thenCompose(
            resources -> {
               List<CompletableFuture<List<Entry<HIDID, ControllerType>>>> futures = new ArrayList<>();

               for (Resource resource : resources) {
                  futures.add(CompletableFuture.supplyAsync(() -> this.readIdentificationResource(resource), executor));
               }

               return Util.sequence(futures)
                  .thenApply(
                     listOfEntries -> listOfEntries.stream().flatMap(Collection::stream).collect(Collectors.toMap(Entry::getKey, Entry::getValue, (a, b) -> b))
                  );
            }
         )
         .thenApply(ControllerTypeManager.Preparations::new);
   }

   private List<Entry<HIDID, ControllerType>> readIdentificationResource(Resource resource) {
      Map<HIDID, ControllerType> typeMap = new HashMap<>();

      try (BufferedReader resourceReader = resource.openAsReader()) {
         JsonReader reader = JsonReader.json5(resourceReader);
         JsonElement json = JsonTreeParser.parse(reader);
         ENTRY_CODEC.listOf().parse(JsonOps.INSTANCE, json).resultOrPartial(CUtil.LOGGER::error).ifPresent(entries -> {
            for (ControllerTypeManager.ControllerTypeEntry entry : entries) {
               for (HIDID hid : entry.hid()) {
                  typeMap.put(hid, entry.type());
               }
            }
         });
      } catch (Exception e) {
         CUtil.LOGGER.error("Failed to read controller identification database!", e);
      }

      return typeMap.entrySet().stream().toList();
   }

   public CompletableFuture<Void> apply(ControllerTypeManager.Preparations data, ResourceManager manager, Executor executor) {
      return CompletableFuture.runAsync(() -> {
         this.typeMap = data.typeMap();
         this.triggerFullTypeReload();
      }, executor);
   }

   public void triggerFullTypeReload() {
      Optional<ControllerManager> controllerManagerOpt = Controlify.instance().getControllerManager();
      if (controllerManagerOpt.isPresent()) {
         ControllerManager controllerManager = controllerManagerOpt.get();

         for (ControllerEntity controller : controllerManager.getConnectedControllers()) {
            this.reloadTypeForController(controllerManager, controller);
         }
      }
   }

   public void reloadTypeForController(ControllerManager controllerManager, ControllerEntity controller) {
      Optional<HIDDevice> hidOpt = controller.info().hid();
      if (!hidOpt.isEmpty()) {
         HIDDevice hid = hidOpt.get();
         ControllerType newType = this.getControllerType(hid.hidid());
         ControllerType oldType = controller.info().type();
         if (!newType.equals(oldType)) {
            controllerManager.reinitController(controller, new ControllerHIDInfo(newType, controller.info().hid()));
         }
      }
   }

   @Override
   public Identifier getReloadId() {
      return ID;
   }

   private record ControllerTypeEntry(List<HIDID> hid, ControllerType type) {
   }

   public record Preparations(Map<HIDID, ControllerType> typeMap) {
   }
}
