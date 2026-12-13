package com.geckolib.cache.model;

import com.geckolib.cache.BakedModelCache;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.google.common.base.Suppliers;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public class BakedGeoModel {
   protected final GeoBone[] topLevelBones;
   protected final Map<String, GeoLocator> locators;
   protected final ModelProperties properties;
   protected final Supplier<Map<String, GeoBone>> boneLookup;

   public BakedGeoModel(GeoBone[] topLevelBones, Map<String, GeoLocator> locators, ModelProperties properties, Supplier<Map<String, GeoBone>> boneLookup) {
      this.topLevelBones = topLevelBones;
      this.locators = locators;
      this.properties = properties;
      this.boneLookup = boneLookup;
   }

   public BakedGeoModel(GeoBone[] topLevelBones, Map<String, GeoLocator> locators, ModelProperties properties) {
      this(topLevelBones, locators, properties, createBoneMap(topLevelBones));
   }

   public GeoBone[] topLevelBones() {
      return this.topLevelBones;
   }

   public Map<String, GeoLocator> locators() {
      return this.locators;
   }

   public ModelProperties properties() {
      return this.properties;
   }

   public Supplier<Map<String, GeoBone>> boneLookup() {
      return this.boneLookup;
   }

   public Optional<GeoBone> getBone(String name) {
      return Optional.ofNullable(this.boneLookup.get().get(name));
   }

   public Optional<GeoLocator> getLocator(String name) {
      return Optional.ofNullable(this.locators.get(name));
   }

   public boolean isMissingno() {
      return this == BakedModelCache.MISSINGNO.get();
   }

   public <R extends GeoRenderState> void render(
      RenderPassInfo<R> renderPassInfo, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int renderColor
   ) {
      for (GeoBone bone : this.topLevelBones()) {
         bone.positionAndRender(renderPassInfo, vertexConsumer, packedLight, packedOverlay, renderColor);
      }
   }

   protected static Supplier<Map<String, GeoBone>> createBoneMap(GeoBone[] topLevelBones) {
      return Suppliers.memoize(() -> {
         Object2ReferenceMap<String, GeoBone> boneMap = new Object2ReferenceOpenHashMap();

         for (GeoBone bone : topLevelBones) {
            boneMap.put(bone.name(), bone);

            for (GeoBone child : collectChildBones(bone)) {
               boneMap.put(child.name(), child);
            }
         }

         return boneMap;
      });
   }

   protected static List<GeoBone> collectChildBones(GeoBone bone) {
      List<GeoBone> bones = new ObjectArrayList();

      for (GeoBone child : bone.children()) {
         bones.add(child);
         bones.addAll(collectChildBones(child));
      }

      return bones;
   }
}
