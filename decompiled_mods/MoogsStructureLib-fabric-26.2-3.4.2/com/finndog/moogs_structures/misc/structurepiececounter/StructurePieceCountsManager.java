package com.finndog.moogs_structures.misc.structurepiececounter;

import com.finndog.moogs_structures.MoogsStructuresCommon;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.Nullable;

public class StructurePieceCountsManager extends SimpleJsonResourceReloadListener<JsonElement> {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().setLenient().disableHtmlEscaping().excludeFieldsWithoutExposeAnnotation().create();
   private static final Codec<JsonElement> JSON_ELEMENT_CODEC = Codec.PASSTHROUGH
      .xmap(dyn -> (JsonElement)dyn.convert(JsonOps.INSTANCE).getValue(), je -> new Dynamic(JsonOps.INSTANCE, je));
   private static final FileToIdConverter FILES = new FileToIdConverter("msl_pieces_spawn_counts", ".json");
   public static final StructurePieceCountsManager STRUCTURE_PIECE_COUNTS_MANAGER = new StructurePieceCountsManager();
   private volatile Map<Identifier, List<StructurePieceCountsObj>> structureToPieceCountsObjs = new HashMap<>();
   private volatile Map<Identifier, Map<Identifier, StructurePieceCountsManager.RequiredPieceNeeds>> cachedRequirePiecesMap = new ConcurrentHashMap<>();
   private volatile Map<Identifier, Map<Identifier, Integer>> cachedMaxCountPiecesMap = new ConcurrentHashMap<>();

   public StructurePieceCountsManager() {
      super(JSON_ELEMENT_CODEC, FILES);
   }

   protected void apply(Map<Identifier, JsonElement> prepared, ResourceManager resourceManager, ProfilerFiller profiler) {
      Map<Identifier, List<StructurePieceCountsObj>> mapBuilder = new HashMap<>();
      prepared.forEach((fileId, jsonElement) -> {
         try {
            mapBuilder.put(fileId, this.getStructurePieceCountsObjs(fileId, jsonElement));
         } catch (Exception e) {
            MoogsStructuresCommon.LOGGER.error("Moog's Structure Lib Error: Couldn't parse msl_pieces_spawn_counts file {} - JSON: {}", fileId, jsonElement, e);
         }
      });
      this.structureToPieceCountsObjs = mapBuilder;
      this.cachedRequirePiecesMap = new ConcurrentHashMap<>();
      this.cachedMaxCountPiecesMap = new ConcurrentHashMap<>();
      StructurePieceCountsAdditionsMerger.performCountsAdditionsDetectionAndMerger(resourceManager);
   }

   private List<StructurePieceCountsObj> getStructurePieceCountsObjs(Identifier fileKey, JsonElement jsonElement) throws Exception {
      List<StructurePieceCountsObj> piecesSpawnCounts = (List<StructurePieceCountsObj>)GSON.fromJson(
         jsonElement.getAsJsonObject().get("pieces_spawn_counts"), (new TypeToken<List<StructurePieceCountsObj>>() {}).getType()
      );

      for (int i = piecesSpawnCounts.size() - 1; i >= 0; i--) {
         StructurePieceCountsObj entry = piecesSpawnCounts.get(i);
         if (entry.alwaysSpawnThisMany != null && entry.neverSpawnMoreThanThisMany != null && entry.alwaysSpawnThisMany > entry.neverSpawnMoreThanThisMany) {
            throw new Exception(
               "Moog's Structure Lib Error: Found "
                  + entry.nbtPieceName
                  + " entry has alwaysSpawnThisMany greater than neverSpawnMoreThanThisMany which is invalid."
            );
         }
      }

      return piecesSpawnCounts;
   }

   public void parseAndAddCountsJSONObj(Identifier structureRL, List<JsonElement> jsonElements) {
      jsonElements.forEach(
         jsonElement -> {
            try {
               this.structureToPieceCountsObjs
                  .computeIfAbsent(structureRL, rl -> new ArrayList<>())
                  .addAll(this.getStructurePieceCountsObjs(structureRL, jsonElement));
            } catch (Exception e) {
               MoogsStructuresCommon.LOGGER
                  .error("Moog's Structure Lib Error: Couldn't parse msl_pieces_spawn_counts file {} - JSON: {}", structureRL, jsonElement, e);
            }
         }
      );
   }

   @Nullable
   public Map<Identifier, StructurePieceCountsManager.RequiredPieceNeeds> getRequirePieces(Identifier structureRL) {
      if (structureRL == null) {
         return null;
      }

      Map<Identifier, List<StructurePieceCountsObj>> counts = this.structureToPieceCountsObjs;
      return !counts.containsKey(structureRL)
         ? null
         : this.cachedRequirePiecesMap
            .computeIfAbsent(
               structureRL,
               rl -> {
                  Map<Identifier, StructurePieceCountsManager.RequiredPieceNeeds> requirePiecesMap = new HashMap<>();
                  List<StructurePieceCountsObj> list = counts.get(rl);
                  if (list != null) {
                     for (StructurePieceCountsObj entry : list) {
                        if (entry.alwaysSpawnThisMany != null) {
                           requirePiecesMap.put(
                              Identifier.tryParse(entry.nbtPieceName),
                              new StructurePieceCountsManager.RequiredPieceNeeds(
                                 entry.alwaysSpawnThisMany, entry.minimumDistanceFromCenterPiece != null ? entry.minimumDistanceFromCenterPiece : 0
                              )
                           );
                        }
                     }
                  }

                  return requirePiecesMap;
               }
            );
   }

   public Map<Identifier, Integer> getMaximumCountForPieces(Identifier structureRL) {
      if (structureRL == null) {
         return Map.of();
      }

      Map<Identifier, List<StructurePieceCountsObj>> counts = this.structureToPieceCountsObjs;
      return this.cachedMaxCountPiecesMap.computeIfAbsent(structureRL, rl -> {
         Map<Identifier, Integer> maxCountPiecesMap = new HashMap<>();
         List<StructurePieceCountsObj> list = counts.get(rl);
         if (list != null) {
            for (StructurePieceCountsObj entry : list) {
               if (entry.neverSpawnMoreThanThisMany != null) {
                  maxCountPiecesMap.put(Identifier.tryParse(entry.nbtPieceName), entry.neverSpawnMoreThanThisMany);
               }
            }
         }

         return maxCountPiecesMap;
      });
   }

   public record RequiredPieceNeeds(int maxLimit, int minDistanceFromCenter) {
      public int getRequiredAmount() {
         return this.maxLimit;
      }

      public int getMinDistanceFromCenter() {
         return this.minDistanceFromCenter;
      }
   }
}
