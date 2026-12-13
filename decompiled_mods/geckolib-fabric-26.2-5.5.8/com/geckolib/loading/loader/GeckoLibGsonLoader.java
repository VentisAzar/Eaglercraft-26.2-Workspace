package com.geckolib.loading.loader;

import com.geckolib.GeckoLibConstants;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.definition.animation.ActorAnimations;
import com.geckolib.loading.definition.geometry.Geometry;
import com.geckolib.loading.definition.geometry.object.ModelFormatVersion;
import com.geckolib.loading.math.MathParser;
import com.geckolib.object.CompoundException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.GsonHelper;

public class GeckoLibGsonLoader implements GeckoLibLoader<JsonObject> {
   @Override
   public String[] supportedExtensions() {
      return new String[]{"json"};
   }

   public JsonObject deserializeGeckoLibModelFile(Identifier resourcePath, Resource resource) throws RuntimeException {
      return readResourceAsJson(resourcePath, resource);
   }

   public JsonObject deserializeGeckoLibAnimationFile(Identifier resourcePath, Resource resource) throws RuntimeException {
      return readResourceAsJson(resourcePath, resource);
   }

   public BakedGeoModel bakeGeckoLibModelFile(Identifier resourcePath, JsonObject raw) throws RuntimeException {
      return deserializeJsonModel(resourcePath, raw).bake(resourcePath);
   }

   public BakedAnimations bakeGeckoLibAnimationsFile(Identifier resourcePath, JsonObject raw, MathParser mathParser) throws RuntimeException {
      return deserializeJsonAnimations(resourcePath, raw).bake(resourcePath, mathParser);
   }

   protected static JsonObject readResourceAsJson(Identifier resourcePath, Resource resource) throws RuntimeException {
      try (Reader reader = resource.openAsReader()) {
         return GsonHelper.parse(reader);
      } catch (IOException ex) {
         throw GeckoLibConstants.exception(resourcePath, "Error reading JSON file", ex);
      }
   }

   protected static Geometry deserializeJsonModel(Identifier resourcePath, JsonObject json) throws RuntimeException {
      if (resourcePath.getPath().endsWith(".animation.json")) {
         throw new IllegalStateException("Found animation file found in models folder! '" + resourcePath + "'");
      }

      Geometry geometry = (Geometry)Geometry.GSON.fromJson(json, Geometry.class);
      ModelFormatVersion matchedVersion = ModelFormatVersion.match(geometry.formatVersion());
      if (matchedVersion == null) {
         GeckoLibConstants.LOGGER.warn("{}: Unknown geo model format version: '{}'. This may not work correctly", resourcePath, geometry.formatVersion());
      } else if (!matchedVersion.isSupported()) {
         GeckoLibConstants.LOGGER
            .error("{}: Unsupported geo model format version: '{}'. {}", resourcePath, geometry.formatVersion(), matchedVersion.getErrorMessage());
      }

      return geometry;
   }

   protected static ActorAnimations deserializeJsonAnimations(Identifier resourcePath, JsonObject json) throws RuntimeException {
      if (resourcePath.getPath().endsWith(".geo.json")) {
         throw new IllegalStateException("Found model file in animations folder! '" + resourcePath + "'");
      }

      try {
         return (ActorAnimations)ActorAnimations.GSON.fromJson(json, ActorAnimations.class);
      } catch (CompoundException ex) {
         throw ex.withMessage(resourcePath + ": Error building animations from JSON");
      } catch (JsonParseException ex) {
         throw new CompoundException(resourcePath + ": Error building animations from JSON", ex);
      } catch (Exception ex) {
         throw GeckoLibConstants.exception(resourcePath, "Error building animations from JSON", ex);
      }
   }
}
