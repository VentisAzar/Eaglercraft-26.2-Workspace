package net.fabricmc.fabric.impl.resource.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.impl.resource.pack.FabricPack;
import net.fabricmc.fabric.impl.resource.pack.ModNioPackResources;
import net.fabricmc.fabric.impl.resource.pack.ModResourcePackCreator;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import org.jetbrains.annotations.Unmodifiable;
import org.slf4j.Logger;

public final class DefaultResourcePackStorage {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Path DATA_DIR = FabricLoader.getInstance().getGameDir().resolve("data");
   private static final Path TRACKER_FILE_PATH = DATA_DIR.resolve("fabric_default_resource_packs.json");
   private static final Path OLD_TRACKER_FILE_PATH = DATA_DIR.resolve("fabricDefaultResourcePacks.dat");
   private static final Codec<Set<String>> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(Codec.STRING.listOf().fieldOf("values").forGetter(List::copyOf)).apply(instance, Set::copyOf)
   );

   public static List<String> process(Collection<String> originalResourcePacks) {
      if (Files.notExists(DATA_DIR)) {
         try {
            Files.createDirectories(DATA_DIR);
         } catch (IOException e) {
            LOGGER.warn("[Fabric Resource Loader] Could not create data directory: {}", DATA_DIR.toAbsolutePath());
         }
      }

      HashSet<String> trackedPacks = new HashSet<>(read());
      HashSet<String> removedPacks = new HashSet<>(trackedPacks);
      LinkedHashSet<String> resourcePacks = new LinkedHashSet<>(originalResourcePacks);
      ArrayList<Pack> profiles = new ArrayList<>();
      ModResourcePackCreator.CLIENT_RESOURCE_PACK_PROVIDER.loadPacks(profiles::add);

      for (Pack profile : profiles) {
         if (!((FabricPack)profile).fabric$isHidden()) {
            PackResources pack = profile.open();

            try {
               if (pack instanceof ModNioPackResources builtinPack && builtinPack.getActivationType().isEnabledByDefault()) {
                  if (trackedPacks.add(builtinPack.packId())) {
                     resourcePacks.add(profile.getId());
                  } else {
                     removedPacks.remove(builtinPack.packId());
                  }
               }
            } catch (Throwable var12) {
               if (pack != null) {
                  try {
                     pack.close();
                  } catch (Throwable var10) {
                     var12.addSuppressed(var10);
                  }
               }

               throw var12;
            }

            if (pack != null) {
               pack.close();
            }
         }
      }

      trackedPacks.removeAll(removedPacks);
      write(trackedPacks);
      return new ArrayList<>(resourcePacks);
   }

   private static @Unmodifiable Set<String> read() {
      if (Files.exists(TRACKER_FILE_PATH)) {
         try {
            Set var2;
            try (Reader fileReader = Files.newBufferedReader(TRACKER_FILE_PATH)) {
               JsonReader reader = new JsonReader(fileReader);

               try {
                  var2 = (Set)CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
               } catch (Throwable var6) {
                  try {
                     reader.close();
                  } catch (Throwable var5) {
                     var6.addSuppressed(var5);
                  }

                  throw var6;
               }

               reader.close();
            }

            return var2;
         } catch (Exception e) {
            LOGGER.warn("[Fabric Resource Loader] Could not read {}", TRACKER_FILE_PATH.toAbsolutePath(), e);
         }
      }

      if (Files.exists(OLD_TRACKER_FILE_PATH)) {
         try {
            CompoundTag data = NbtIo.readCompressed(OLD_TRACKER_FILE_PATH, NbtAccounter.unlimitedHeap());
            return CODEC.parse(NbtOps.INSTANCE, data).result().orElse(Set.of());
         } catch (Exception e) {
            LOGGER.warn("[Fabric Resource Loader] Could not read {}", OLD_TRACKER_FILE_PATH.toAbsolutePath(), e);
         }
      }

      return Set.of();
   }

   private static void write(Set<String> values) {
      try {
         Files.writeString(TRACKER_FILE_PATH, ((JsonElement)CODEC.encodeStart(JsonOps.INSTANCE, values).getOrThrow()).toString());
      } catch (Exception e) {
         LOGGER.warn("[Fabric Resource Loader] Could not read {}", TRACKER_FILE_PATH.toAbsolutePath(), e);
      }
   }
}
