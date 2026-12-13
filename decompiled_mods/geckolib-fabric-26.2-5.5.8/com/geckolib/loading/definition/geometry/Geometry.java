package com.geckolib.loading.definition.geometry;

import com.geckolib.GeckoLibConstants;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.GeoLocator;
import com.geckolib.util.JsonUtil;
import com.google.common.base.Joiner;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public record Geometry(String formatVersion, boolean debug, GeometryDefinition[] definitions) {
   public static final Gson GSON = new GsonBuilder()
      .setStrictness(Strictness.LENIENT)
      .registerTypeAdapter(Geometry.class, gsonDeserializer())
      .registerTypeAdapter(GeometryBone.class, GeometryBone.gsonDeserializer())
      .registerTypeAdapter(GeometryCube.class, GeometryCube.gsonDeserializer())
      .registerTypeAdapter(GeometryDefinition.class, GeometryDefinition.gsonDeserializer())
      .registerTypeAdapter(GeometryDescription.class, GeometryDescription.gsonDeserializer())
      .registerTypeAdapter(GeometryLocator.class, GeometryLocator.gsonDeserializer())
      .registerTypeAdapter(GeometryPolyIndex.class, GeometryPolyIndex.gsonDeserializer())
      .registerTypeAdapter(GeometryPolyIndices.class, GeometryPolyIndices.gsonDeserializer())
      .registerTypeAdapter(GeometryPolyMesh.class, GeometryPolyMesh.gsonDeserializer())
      .registerTypeAdapter(GeometryTextureMesh.class, GeometryTextureMesh.gsonDeserializer())
      .registerTypeAdapter(GeometryUv.class, GeometryUv.gsonDeserializer())
      .registerTypeAdapter(GeometryUvMapping.class, GeometryUvMapping.gsonDeserializer())
      .registerTypeAdapter(GeometryUvMappingDetails.class, GeometryUvMappingDetails.gsonDeserializer())
      .registerTypeAdapter(GeometryUvPair.class, GeometryUvPair.gsonDeserializer())
      .create();

   public static JsonDeserializer<Geometry> gsonDeserializer() throws JsonParseException {
      return (json, var1, context) -> {
         JsonObject obj = json.getAsJsonObject();
         String version = GsonHelper.getAsString(obj, "format_version");
         boolean debug = GsonHelper.getAsBoolean(obj, "debug", false);
         GeometryDefinition[] definitions = JsonUtil.jsonArrayToObjectArray(
            GsonHelper.getAsJsonArray(obj, "minecraft:geometry", null), context, GeometryDefinition.class
         );
         if (definitions != null && definitions.length != 0) {
            return new Geometry(version, debug, definitions);
         } else {
            throw new JsonParseException("No geometry definitions found in model file!");
         }
      };
   }

   public BakedGeoModel bake(Identifier resourcePath) throws RuntimeException {
      GeometryDefinition geometryDefinition = this.definitions[0];
      GeometryDescription description = geometryDefinition.description();
      Map<String, GeoLocator> locators = new Object2ReferenceOpenHashMap();
      GeoBone[] topLevelBones = this.bakeTopLevelBones(geometryDefinition, locators);
      return new BakedGeoModel(topLevelBones, locators, (description == null ? GeometryDescription.EMPTY : description).bake(resourcePath));
   }

   private GeoBone[] bakeTopLevelBones(GeometryDefinition definition, Map<String, GeoLocator> locators) {
      if (definition.bones() == null) {
         return new GeoBone[0];
      }

      GeometryDescription geometryDescription = definition.description() == null ? GeometryDescription.EMPTY : definition.description();
      Geometry.BonesCollection bonesCollection = this.sortBones(definition.bones());
      GeoBone[] topLevelBones = new GeoBone[bonesCollection.size()];
      BiConsumer<GeoBone, GeoLocator> locatorConsumer = (bonex, locator) -> {
         if (locators.put(locator.name(), locator) != null) {
            GeckoLibConstants.LOGGER.error("Duplicate locator name found in bone '{}': '{}'", bonex.name(), locator.name());
         }
      };

      for (int i = 0; i < topLevelBones.length; i++) {
         GeometryBone geometryBone = bonesCollection.getBone(i);
         GeoBone bone = geometryBone.bake(null, geometryDescription, bonesCollection.childBonesMap(), locatorConsumer);
         topLevelBones[i] = bone;
      }

      return topLevelBones;
   }

   private Geometry.BonesCollection sortBones(GeometryBone[] bones) {
      List<GeometryBone> topLevelBones = new ObjectArrayList();
      Map<String, List<GeometryBone>> childBones = new Object2ObjectOpenHashMap();

      for (GeometryBone bone : bones) {
         if (bone.parent() == null) {
            topLevelBones.add(bone);
         } else {
            childBones.computeIfAbsent(bone.parent(), var0 -> new ObjectArrayList()).add(bone);
         }
      }

      return new Geometry.BonesCollection(bones, topLevelBones, childBones);
   }

   private record BonesCollection(GeometryBone[] allBones, List<GeometryBone> topLevelBones, Map<String, List<GeometryBone>> childBonesMap) {
      BonesCollection {
         this.validateBoneStructure(allBones, childBonesMap);
      }

      public GeometryBone getBone(int index) {
         return this.topLevelBones.get(index);
      }

      public int size() {
         return this.topLevelBones.size();
      }

      private void validateBoneStructure(GeometryBone[] allBones, Map<String, List<GeometryBone>> childBones) throws IllegalArgumentException {
         Set<String> bones = new HashSet<>(allBones.length);

         for (Entry<String, List<GeometryBone>> entry : childBones.entrySet()) {
            String parent = entry.getKey();

            for (GeometryBone bone : entry.getValue()) {
               if (parent.equals(bone.name())) {
                  throw new IllegalArgumentException("Invalid model definition. Bone has defined itself as its own parent: " + bone.name());
               }
            }
         }

         for (GeometryBone bone : allBones) {
            bones.add(bone.name());
         }

         for (String parentBone : childBones.keySet()) {
            if (!bones.contains(parentBone)) {
               throw new IllegalArgumentException(
                  "Invalid model definition. Found bone with undefined parent (children -> parent): "
                     + Joiner.on(',').join(childBones.get(parentBone))
                     + " -> "
                     + parentBone
               );
            }
         }
      }
   }
}
