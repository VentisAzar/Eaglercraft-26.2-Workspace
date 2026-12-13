package com.mr_toad.lib.mtjava;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.util.Pair;
import com.mr_toad.lib.mtjava.util.ImmutablePair;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.StringUtils;

public class MtJava {
   public static final Pattern HEXADECIMAL = Pattern.compile("\\p{XDigit}+");
   public static final DateFormat TIMESTAMP_FORMAT = new SimpleDateFormat("HH:mm:ss:SS");
   public static final Runnable NOTHING = () -> {};

   public static <F, S, P extends Pair<F, S>> ImmutablePair<F, S> toImmutablePair(P pair) {
      return ImmutablePair.of((F)pair.getFirst(), (S)pair.getSecond());
   }

   public static double percents(double percent) {
      return Mth.clamp(percent, 0.0, 1.0);
   }

   public static float percents(float percent) {
      return Mth.clamp(percent, 0.0F, 1.0F);
   }

   public static double degrees(double deg) {
      return Mth.clamp(deg, -180.0, 180.0);
   }

   public static float degrees(float deg) {
      return Mth.clamp(deg, -180.0F, 180.0F);
   }

   public static <K, V> ImmutableMap<K, V> inverseMap(Map<V, K> source) {
      Builder<K, V> builder = ImmutableMap.builder();
      source.forEach((v, k) -> builder.put(k, v));
      return builder.build();
   }

   public static String timestamp(long millis) {
      return TIMESTAMP_FORMAT.format(millis);
   }

   public static int rgb2Argb(int input) {
      int r = input >> 16 & 0xFF;
      int g = input >> 8 & 0xFF;
      int b = input & 0xFF;
      return ARGB.color(255, r, g, b);
   }

   public static String rgb2Hex(int color, boolean hasAlpha) {
      return "#" + StringUtils.leftPad(Integer.toHexString(color), hasAlpha ? 8 : 6, '0');
   }
}
