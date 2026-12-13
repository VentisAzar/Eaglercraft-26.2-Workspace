package com.geckolib.cache;

import com.geckolib.GeckoLibConstants;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.cache.model.GeoLocator;
import com.geckolib.cache.model.GeoQuad;
import com.geckolib.cache.model.GeoVertex;
import com.geckolib.cache.model.ModelProperties;
import com.geckolib.cache.model.cuboid.CuboidGeoBone;
import com.geckolib.cache.model.cuboid.GeoCube;
import com.google.common.base.Suppliers;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;

public record BakedModelCache(Map<Identifier, BakedGeoModel> cache) {
   public static final Supplier<BakedGeoModel> MISSINGNO = createMissingModel();

   public int size() {
      return this.cache.size();
   }

   public BakedGeoModel getModel(Identifier modelFile) {
      BakedGeoModel model = this.cache.get(modelFile);
      if (model == null) {
         Identifier strippedPath = stripLegacyPath(modelFile);
         if (!modelFile.equals(strippedPath)) {
            GeckoLibConstants.LOGGER.error("Superfluous prefix or suffix found in model resource path: '{}'. Should be '{}'", modelFile, strippedPath);
            model = this.cache.get(strippedPath);
         }

         if (model == null) {
            GeckoLibConstants.LOGGER.error("Unable to find model: {}", modelFile);
            return MISSINGNO.get();
         }
      }

      return model;
   }

   @Deprecated(forRemoval = true)
   @Internal
   private static Identifier stripLegacyPath(Identifier legacyPath) {
      String path = legacyPath.getPath();
      if (path.startsWith("geckolib/")) {
         path = path.substring(9);
      }

      if (path.startsWith("models/")) {
         path = path.substring(7);
      }

      if (path.endsWith(".json")) {
         path = path.substring(0, path.length() - 5);
      }

      if (path.endsWith(".geo")) {
         path = path.substring(0, path.length() - 4);
      }

      return !path.equals(legacyPath.getPath()) ? legacyPath.withPath(path) : legacyPath;
   }

   private static Supplier<BakedGeoModel> createMissingModel() {
      return Suppliers.memoize(
         () -> {
            GeoVertex[] vertices = new GeoVertex[]{
               new GeoVertex(-0.5F, 1.0F, 0.5F, 1.0F, 0.0F),
               new GeoVertex(-0.5F, 1.0F, -0.5F, 0.0F, 0.0F),
               new GeoVertex(-0.5F, 0.0F, -0.5F, 0.0F, 1.0F),
               new GeoVertex(-0.5F, 0.0F, 0.5F, 1.0F, 1.0F)
            };
            GeoQuad[] quads = new GeoQuad[]{
               new GeoQuad(vertices, -1.0F, 0.0F, 0.0F, Direction.WEST),
               new GeoQuad(vertices, 1.0F, 0.0F, 0.0F, Direction.EAST),
               new GeoQuad(vertices, 0.0F, 0.0F, -1.0F, Direction.NORTH),
               new GeoQuad(vertices, 0.0F, 0.0F, 1.0F, Direction.SOUTH),
               new GeoQuad(vertices, 0.0F, 1.0F, 0.0F, Direction.UP),
               new GeoQuad(vertices, 0.0F, -1.0F, 0.0F, Direction.DOWN)
            };
            GeoBone[] topLevelBones = new GeoBone[]{
               new CuboidGeoBone(
                  null,
                  "Main",
                  new GeoBone[0],
                  new GeoCube[]{new GeoCube(quads, Vec3.ZERO, Vec3.ZERO, new Vec3(16.0, 16.0, 16.0))},
                  new GeoLocator[0],
                  0.0F,
                  0.0F,
                  0.0F,
                  0.0F,
                  0.0F,
                  0.0F
               )
            };
            ModelProperties modelProperties = new ModelProperties(
               GeckoLibConstants.id("internal/missingno"), "geometry.unknown", 2.5F, 2.5F, new Vec3(0.0, 0.75, 0.0), 16, 16
            );
            return new BakedGeoModel(topLevelBones, Map.of(), modelProperties);
         }
      );
   }
}
