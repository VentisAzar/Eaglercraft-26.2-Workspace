package dev.isxander.controlify.utils;

import dev.isxander.controlify.platform.client.PlatformClientUtil;
import dev.isxander.controlify.utils.log.ControlifyLogger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.HolderSet;
import net.minecraft.core.TypedInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import org.apache.commons.codec.binary.Hex;
import org.slf4j.LoggerFactory;

public class CUtil {
   public static final ControlifyLogger LOGGER = ControlifyLogger.createMasterLogger(LoggerFactory.getLogger("Controlify"));

   public static Identifier rl(String path) {
      return Identifier.fromNamespaceAndPath("controlify", path);
   }

   public static void openUri(String uri) {
      Util.getPlatform().openUri(uri);
   }

   public static <T> Supplier<T> lazyInit(Supplier<T> supplier) {
      return new Supplier<T>() {
         private Object created = null;

         @Override
         public T get() {
            if (this.created == null) {
               this.created = supplier.get();
            }

            return (T)this.created;
         }
      };
   }

   public static String createUIDFromBytes(byte[]... bytes) {
      MessageDigest md;
      try {
         md = MessageDigest.getInstance("MD5");
      } catch (NoSuchAlgorithmException e) {
         throw new IllegalStateException("Could not get MD5 hash.", e);
      }

      for (byte[] b : bytes) {
         md.update(b);
      }

      byte[] digest = md.digest();
      return Hex.encodeHexString(digest);
   }

   public static void sleepChecked(long millis) {
      try {
         Thread.sleep(millis);
      } catch (InterruptedException e) {
         LOGGER.error("Failed to sleep for {}ms", e, millis);
      }
   }

   public static <T extends StringRepresentable> Function<String, T> createNameLookup(T[] values, Function<String, String> keyFunction) {
      Map<String, T> map = Arrays.<StringRepresentable>stream(values)
         .collect(
            Collectors.toMap(stringRepresentable -> keyFunction.apply(stringRepresentable.getSerializedName()), stringRepresentable -> (T)stringRepresentable)
         );
      return string -> string == null ? null : map.get(string);
   }

   public static float positiveAxis(float value) {
      return value < 0.0F ? 0.0F : value;
   }

   public static float negativeAxis(float value) {
      return value > 0.0F ? 0.0F : -value;
   }

   public static float mapShortToFloat(short value) {
      return Mth.clampedMap(value, -32768.0F, 0.0F, -1.0F, 0.0F) + Mth.clampedMap(value, 0.0F, 32767.0F, 0.0F, 1.0F);
   }

   public static short mapFloatToShort(float value) {
      value = Mth.clamp(value, -1.0F, 1.0F);
      float scale = 32767.5F - 0.5F * Math.signum(value);
      return (short)Math.round(value * scale);
   }

   public static <T> boolean isInWithLocalFallback(TypedInstance<T> type, HolderSet<T> items) {
      return items.unwrapKey().map(tag -> PlatformClientUtil.isInWithLocalFallback((TagKey<T>)tag, type.typeHolder())).orElseGet(() -> type.is(items));
   }
}
