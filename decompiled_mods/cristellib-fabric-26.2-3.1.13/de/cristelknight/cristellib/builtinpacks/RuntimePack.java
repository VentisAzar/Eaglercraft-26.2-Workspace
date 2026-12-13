package de.cristelknight.cristellib.builtinpacks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import de.cristelknight.cristellib.Constants;
import de.cristelknight.cristellib.platform.Services;
import de.cristelknight.cristellib.util.JsonHelper;
import de.cristelknight.cristellib.util.runtimepack.RuntimePackUtil;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources.ResourceOutput;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class RuntimePack implements PackResources {
   public static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
   private final Lock waiting = new ReentrantLock();
   private final Map<Identifier, Supplier<byte[]>> data = new ConcurrentHashMap<>();
   private final Map<Identifier, Supplier<byte[]>> assets = new ConcurrentHashMap<>();
   private final Map<List<String>, Supplier<byte[]>> root = new ConcurrentHashMap<>();
   public final int packVersion;
   private final String id;
   private final PackLocationInfo metadata;

   public RuntimePack(Identifier id, int version, String description, @Nullable InputStream imageStream) {
      this.packVersion = version;
      this.id = id.toString();
      this.metadata = new PackLocationInfo(this.id, Component.literal(description), new BuiltinResourcePackSource(), Optional.empty());
      if (imageStream != null) {
         byte[] image = RuntimePackUtil.extractImageBytes(imageStream);
         if (image != null) {
            this.addRootResource("pack.png", image);
         }
      }

      if (!this.hasRootResource("pack.mcmeta")) {
         JsonObject object = new JsonObject();
         JsonObject pack = new JsonObject();
         pack.addProperty("pack_format", this.packVersion);
         pack.addProperty("min_format", this.packVersion);
         pack.addProperty("max_format", this.packVersion);
         pack.addProperty("description", description);
         object.add("pack", pack);
         this.addRootResource("pack.mcmeta", RuntimePackUtil.serializeJson(object));
      }
   }

   protected Map<Identifier, Supplier<byte[]>> getSys(PackType side) {
      return side == PackType.CLIENT_RESOURCES ? this.assets : this.data;
   }

   public byte[] addStructureSet(Identifier identifier, JsonObject set) {
      return this.addDataForJsonLocation("worldgen/structure_set", identifier, set);
   }

   public boolean removeStructureSet(Identifier identifier) {
      return this.removeDataForJsonLocation("worldgen/structure_set", identifier);
   }

   public byte[] addBiome(Identifier identifier, JsonObject biome) {
      return this.addDataForJsonLocation("worldgen/biome", identifier, biome);
   }

   public byte[] addStructure(Identifier identifier, JsonObject structure) {
      return this.addDataForJsonLocation("worldgen/structure", identifier, structure);
   }

   public byte[] addLootTable(Identifier identifier, JsonObject table) {
      return this.addDataForJsonLocation("loot_tables", identifier, table);
   }

   public byte @Nullable [] addDataForJsonLocationFromPath(String prefix, Identifier identifier, String fromSubPath, String fromModID) {
      return JsonHelper.getElement(fromModID, fromSubPath) instanceof JsonObject object ? this.addDataForJsonLocation(prefix, identifier, object) : null;
   }

   public byte[] addDataForJsonLocation(String prefix, Identifier identifier, JsonObject object) {
      return this.addAndSerializeDataForLocation(prefix, "json", identifier, object);
   }

   public boolean removeDataForJsonLocation(String prefix, Identifier identifier) {
      return this.removeDataForLocation(prefix, "json", identifier);
   }

   public byte[] addAndSerializeDataForLocation(String prefix, String end, Identifier identifier, JsonObject object) {
      return this.addData(
         Identifier.fromNamespaceAndPath(identifier.getNamespace(), prefix + "/" + identifier.getPath() + "." + end), RuntimePackUtil.serializeJson(object)
      );
   }

   public boolean removeDataForLocation(String prefix, String end, Identifier identifier) {
      return this.removeData(Identifier.fromNamespaceAndPath(identifier.getNamespace(), prefix + "/" + identifier.getPath() + "." + end));
   }

   public byte[] addData(Identifier path, byte[] data) {
      this.lock();

      try {
         this.data.put(path, () -> data);
         return data;
      } finally {
         this.waiting.unlock();
      }
   }

   public byte[] addImageAsset(Identifier path, String modId, String subPath) {
      InputStream stream = Services.PLATFORM.getResourceStream(modId, subPath);
      if (stream == null) {
         return null;
      }

      byte[] asset = RuntimePackUtil.extractImageBytes(stream);
      return this.addAsset(path, asset);
   }

   public byte[] addAsset(Identifier path, byte[] asset) {
      this.lock();

      try {
         this.assets.put(path, () -> asset);
         return asset;
      } finally {
         this.waiting.unlock();
      }
   }

   public boolean removeData(Identifier path) {
      this.lock();

      try {
         return this.data.remove(path) != null;
      } finally {
         this.waiting.unlock();
      }
   }

   public void removeAsset(Identifier path) {
      this.lock();

      try {
         this.assets.remove(path);
      } finally {
         this.waiting.unlock();
      }
   }

   public byte[] addRootResource(String path, byte[] data) {
      this.lock();

      try {
         this.root.put(Arrays.asList(path.split("/")), () -> data);
         return data;
      } finally {
         this.waiting.unlock();
      }
   }

   @Nullable
   public IoSupplier<InputStream> getRootResource(String @NotNull ... strings) {
      this.lock();

      try {
         Supplier<byte[]> supplier = this.root.get(Arrays.asList(strings));
         return supplier == null ? null : () -> new ByteArrayInputStream(supplier.get());
      } finally {
         this.waiting.unlock();
      }
   }

   public boolean hasRootResource(String @NotNull ... strings) {
      this.lock();

      try {
         return this.root.containsKey(Arrays.asList(strings));
      } finally {
         this.waiting.unlock();
      }
   }

   @Nullable
   public IoSupplier<InputStream> getResource(@NotNull PackType packType, @NotNull Identifier id) {
      this.lock();

      try {
         Supplier<byte[]> supplier = this.getSys(packType).get(id);
         return supplier == null ? null : () -> new ByteArrayInputStream(supplier.get());
      } finally {
         this.waiting.unlock();
      }
   }

   @Nullable
   public JsonObject getResourceAsJson(PackType packType, Identifier location) {
      IoSupplier<InputStream> stream = this.getResource(packType, location);

      try {
         return GsonHelper.parse(new InputStreamReader((InputStream)stream.get(), StandardCharsets.UTF_8));
      } catch (IOException | NullPointerException ex) {
         Constants.LOG.error("Couldn't get JsonObject from location: {}", location, ex);
         return null;
      }
   }

   public boolean hasData(Identifier location) {
      this.lock();

      try {
         return this.data.containsKey(location);
      } finally {
         this.waiting.unlock();
      }
   }

   public boolean hasAsset(Identifier location) {
      this.lock();

      try {
         return this.assets.containsKey(location);
      } finally {
         this.waiting.unlock();
      }
   }

   public void listResources(@NotNull PackType packType, @NotNull String namespace, @NotNull String prefix, @NotNull ResourceOutput resourceOutput) {
      this.lock();

      try {
         for (Identifier identifier : this.getSys(packType).keySet()) {
            Supplier<byte[]> supplier = this.getSys(packType).get(identifier);
            if (supplier != null && identifier.getNamespace().equals(namespace) && identifier.getPath().contains(prefix + "/")) {
               IoSupplier<InputStream> inputSupplier = () -> new ByteArrayInputStream(supplier.get());
               resourceOutput.accept(identifier, inputSupplier);
            }
         }
      } finally {
         this.waiting.unlock();
      }
   }

   @NotNull
   public Set<String> getNamespaces(@NotNull PackType packType) {
      this.lock();

      try {
         Set<String> namespaces = new HashSet<>();

         for (Identifier identifier : this.getSys(packType).keySet()) {
            namespaces.add(identifier.getNamespace());
         }

         return namespaces;
      } finally {
         this.waiting.unlock();
      }
   }

   @Nullable
   public <T> T getMetadataSection(@NonNull MetadataSectionType<T> metadataSectionType) {
      InputStream stream = null;

      try {
         IoSupplier<InputStream> supplier = this.getRootResource("pack.mcmeta");
         if (supplier != null) {
            stream = (InputStream)supplier.get();
         }
      } catch (IOException e) {
         throw new RuntimeException(Constants.getWithPrefix("Error loading pack.mcmeta from: " + this.packId()), e);
      }

      if (stream == null) {
         throw new RuntimeException(Constants.getWithPrefix("Couldn't find pack.mcmeta of Runtime Pack: " + this.packId()));
      }

      ResourceMetadata resourceMetadata;
      try {
         resourceMetadata = ResourceMetadata.fromJsonStream(stream);
      } catch (IOException e) {
         throw new RuntimeException(Constants.getWithPrefix("Error reading pack.mcmeta from: " + this.packId()), e);
      }

      Optional<T> section = resourceMetadata.getSection(metadataSectionType);
      return section.orElse(null);
   }

   @NotNull
   public PackLocationInfo location() {
      return this.metadata;
   }

   @NotNull
   public String packId() {
      return this.id;
   }

   private void lock() {
      this.waiting.lock();
   }

   public void clear(PackType packType) {
      this.lock();

      try {
         this.getSys(packType).clear();
      } finally {
         this.waiting.unlock();
      }
   }

   public void close() {
      Constants.LOG.debug("Closing Runtime Pack: {}", this.id);
   }

   public void dumpToFolder(Path output) throws IOException {
      this.lock();

      try {
         for (Entry<List<String>, Supplier<byte[]>> entry : this.root.entrySet()) {
            List<String> pathParts = entry.getKey();
            Path filePath = output.resolve(Paths.get("", pathParts.toArray(new String[0])));
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, entry.getValue().get(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
         }

         for (Entry<Identifier, Supplier<byte[]>> entry : this.data.entrySet()) {
            Identifier rl = entry.getKey();
            Path filePath = output.resolve(Paths.get("data", rl.getNamespace(), rl.getPath()));
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, entry.getValue().get(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
         }

         for (Entry<Identifier, Supplier<byte[]>> entry : this.assets.entrySet()) {
            Identifier rl = entry.getKey();
            Path filePath = output.resolve(Paths.get("assets", rl.getNamespace(), rl.getPath()));
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, entry.getValue().get(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
         }
      } finally {
         this.waiting.unlock();
      }
   }
}
