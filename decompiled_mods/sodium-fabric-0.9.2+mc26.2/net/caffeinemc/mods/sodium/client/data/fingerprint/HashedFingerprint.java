package net.caffeinemc.mods.sodium.client.data.fingerprint;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import net.caffeinemc.mods.sodium.client.services.PlatformRuntimeInformation;
import net.caffeinemc.mods.sodium.client.util.FileUtil;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public record HashedFingerprint(
   @SerializedName("v") int version,
   @SerializedName("s") @NonNull String saltHex,
   @SerializedName("u") @NonNull String uuidHashHex,
   @SerializedName("p") @NonNull String pathHashHex,
   @SerializedName("t") long timestamp
) {
   public static final int CURRENT_VERSION = 1;

   public static @Nullable HashedFingerprint loadFromDisk() {
      Path path = getFilePath();
      if (!Files.exists(path)) {
         return null;
      }

      HashedFingerprint data;
      try {
         data = (HashedFingerprint)new Gson().fromJson(Files.readString(path), HashedFingerprint.class);
      } catch (IOException e) {
         throw new RuntimeException("Failed to load data file", e);
      }

      return data.version() != 1 ? null : data;
   }

   public static void writeToDisk(@NonNull HashedFingerprint data) {
      Objects.requireNonNull(data);

      try {
         FileUtil.writeTextRobustly(new Gson().toJson(data), getFilePath());
      } catch (IOException e) {
         throw new RuntimeException("Failed to save data file", e);
      }
   }

   private static Path getFilePath() {
      return PlatformRuntimeInformation.getInstance().getConfigDirectory().resolve("sodium-fingerprint.json");
   }
}
