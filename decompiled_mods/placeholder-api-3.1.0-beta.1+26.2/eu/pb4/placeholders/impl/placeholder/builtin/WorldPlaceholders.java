package eu.pb4.placeholders.impl.placeholder.builtin;

import eu.pb4.placeholders.api.PlaceholderResult;
import eu.pb4.placeholders.api.Placeholders;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.NaturalSpawner.SpawnState;

public class WorldPlaceholders {
   static final int CHUNK_AREA = (int)Math.pow(17.0, 2.0);

   public static void register() {
      Placeholders.registerCommon(Identifier.fromNamespaceAndPath("world", "time"), (ctx, arg) -> {
         if (!ctx.hasLevel()) {
            return PlaceholderResult.invalid("Missing world!");
         }

         Level world = ctx.level();
         long dayTime = (long)(world.getDefaultClockTime() * 3.6 / 60.0);
         return PlaceholderResult.value(String.format("%02d:%02d", (dayTime / 60L + 6L) % 24L, dayTime % 60L));
      });
      Placeholders.registerCommon(Identifier.fromNamespaceAndPath("world", "time_alt"), (ctx, arg) -> {
         if (!ctx.hasLevel()) {
            return PlaceholderResult.invalid("Missing world!");
         }

         Level world = ctx.level();
         long dayTime = (long)(world.getDefaultClockTime() * 3.6 / 60.0);
         long x = (dayTime / 60L + 6L) % 24L;
         long y = x % 12L;
         if (y == 0L) {
            y = 12L;
         }

         return PlaceholderResult.value(String.format("%02d:%02d %s", y, dayTime % 60L, x > 11L ? "PM" : "AM"));
      });
      Placeholders.registerCommon(Identifier.fromNamespaceAndPath("world", "day"), (ctx, arg) -> {
         if (!ctx.hasLevel()) {
            return PlaceholderResult.invalid("Missing world!");
         }

         Level world = ctx.level();
         return PlaceholderResult.value(world.getDefaultClockTime() / 24000L + "");
      });
      Placeholders.registerCommon(Identifier.fromNamespaceAndPath("world", "id"), (ctx, arg) -> {
         if (!ctx.hasLevel()) {
            return PlaceholderResult.invalid("Missing world!");
         }

         Level world = ctx.level();
         return PlaceholderResult.value(world.dimension().identifier().toString());
      });
      Placeholders.registerCommon(Identifier.fromNamespaceAndPath("world", "name"), (ctx, arg) -> {
         if (!ctx.hasLevel()) {
            return PlaceholderResult.invalid("Missing world!");
         }

         Level world = ctx.level();
         List<String> parts = new ArrayList<>();
         String[] words = world.dimension().identifier().getPath().split("_");

         for (String word : words) {
            String[] s = word.split("", 2);
            s[0] = s[0].toUpperCase(Locale.ROOT);
            parts.add(String.join("", s));
         }

         return PlaceholderResult.value(String.join(" ", parts));
      });
      Placeholders.registerCommon(Identifier.fromNamespaceAndPath("world", "player_count"), (ctx, arg) -> {
         if (!ctx.hasLevel()) {
            return PlaceholderResult.invalid("Missing world!");
         }

         Level world = ctx.level();
         return PlaceholderResult.value(world.players().size() + "");
      });
      Placeholders.registerServer(
         Identifier.fromNamespaceAndPath("world", "mob_count_colored"),
         (ctx, arg) -> {
            ServerLevel world;
            if (ctx.serverPlayer() != null) {
               world = ctx.serverPlayer().level();
            } else {
               world = ctx.server().overworld();
            }

            SpawnState info = world.getChunkSource().getLastSpawnState();
            MobCategory spawnGroup = null;
            if (arg != null) {
               spawnGroup = MobCategory.valueOf(arg.toUpperCase(Locale.ROOT));
            }

            if (spawnGroup != null) {
               int count = info.getMobCategoryCounts().getInt(spawnGroup);
               int cap = spawnGroup.getMaxInstancesPerChunk() * info.getSpawnableChunkCount() / CHUNK_AREA;
               return PlaceholderResult.value(
                  count > 0
                     ? Component.literal(count + "")
                        .withStyle(
                           count > cap
                              ? ChatFormatting.LIGHT_PURPLE
                              : (count > 0.8 * cap ? ChatFormatting.RED : (count > 0.5 * cap ? ChatFormatting.GOLD : ChatFormatting.GREEN))
                        )
                     : Component.literal("-").withStyle(ChatFormatting.GRAY)
               );
            }

            int cap = 0;

            for (MobCategory group : MobCategory.values()) {
               cap += group.getMaxInstancesPerChunk();
            }

            cap = cap * info.getSpawnableChunkCount() / CHUNK_AREA;
            int count = 0;
            Iterator i$ = info.getMobCategoryCounts().values().iterator();

            while (i$.hasNext()) {
               int value = (Integer)i$.next();
               count += value;
            }

            return PlaceholderResult.value(
               count > 0
                  ? Component.literal(count + "")
                     .withStyle(
                        count > cap
                           ? ChatFormatting.LIGHT_PURPLE
                           : (count > 0.8 * cap ? ChatFormatting.RED : (count > 0.5 * cap ? ChatFormatting.GOLD : ChatFormatting.GREEN))
                     )
                  : Component.literal("-").withStyle(ChatFormatting.GRAY)
            );
         }
      );
      Placeholders.registerServer(Identifier.fromNamespaceAndPath("world", "mob_count"), (ctx, arg) -> {
         ServerLevel world;
         if (ctx.serverPlayer() != null) {
            world = ctx.serverPlayer().level();
         } else {
            world = ctx.server().overworld();
         }

         SpawnState info = world.getChunkSource().getLastSpawnState();
         MobCategory spawnGroup = null;
         if (arg != null) {
            spawnGroup = MobCategory.valueOf(arg.toUpperCase(Locale.ROOT));
         }

         if (spawnGroup != null) {
            return PlaceholderResult.value(info.getMobCategoryCounts().getInt(spawnGroup) + "");
         }

         int x = 0;
         Iterator i$ = info.getMobCategoryCounts().values().iterator();

         while (i$.hasNext()) {
            int value = (Integer)i$.next();
            x += value;
         }

         return PlaceholderResult.value(x + "");
      });
      Placeholders.registerServer(Identifier.fromNamespaceAndPath("world", "mob_cap"), (ctx, arg) -> {
         ServerLevel world;
         if (ctx.serverPlayer() != null) {
            world = ctx.serverPlayer().level();
         } else {
            world = ctx.server().overworld();
         }

         SpawnState info = world.getChunkSource().getLastSpawnState();
         MobCategory spawnGroup = null;
         if (arg != null) {
            spawnGroup = MobCategory.valueOf(arg.toUpperCase(Locale.ROOT));
         }

         if (spawnGroup != null) {
            return PlaceholderResult.value(spawnGroup.getMaxInstancesPerChunk() * info.getSpawnableChunkCount() / CHUNK_AREA + "");
         }

         int x = 0;

         for (MobCategory group : MobCategory.values()) {
            x += group.getMaxInstancesPerChunk();
         }

         return PlaceholderResult.value(x * info.getSpawnableChunkCount() / CHUNK_AREA + "");
      });
      Placeholders.registerCommon(Identifier.fromNamespaceAndPath("world", "weather"), (ctx, arg) -> {
         if (!ctx.hasLevel()) {
            return PlaceholderResult.invalid("Missing world!");
         }

         Level world = ctx.level();
         return PlaceholderResult.value(world.isThundering() ? "rain & thunder" : (world.isRaining() ? "rain" : "clear"));
      });
   }
}
