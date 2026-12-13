package com.terraformersmc.cinderscapes.init;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.ramixin.mixson.Mixson;
import net.ramixin.mixson.enums.ErrorPolicy;
import net.ramixin.mixson.enums.Lifetime;
import net.ramixin.mixson.util.Index;

public final class CinderscapesArmorTrimItemModels {
   private static final List<String> ARMORS = List.of("helmet", "chestplate", "leggings", "boots");
   private static final List<String> ARMOR_MATERIALS = List.of("leather", "copper", "chainmail", "iron", "golden", "diamond", "netherite");

   private CinderscapesArmorTrimItemModels() {
   }

   public static void init() {
      ARMORS.forEach(armor -> ARMOR_MATERIALS.forEach(armorMaterial -> registerAddTrimsToArmor(armor, armorMaterial)));
      registerAddTrimsToArmor("helmet", "turtle");
      registerAddTrimsToAtlas("armor_trims");
      registerAddTrimsToAtlas("items");
   }

   private static void registerAddTrimsToArmor(String armor, String armorMaterial) {
      String eventName = "cinderscapes:add_trims_to_" + armorMaterial + "_" + armor;
      Index eventIndex = new Index(Identifier.withDefaultNamespace("items/" + armorMaterial + "_" + armor), 0);
      Mixson.registerEvent(1000, Lifetime.PERSISTENT, ErrorPolicy.THROW, eventName, eventIndex::idEquals, context -> {
         JsonElement elem = (JsonElement)context.getFile();
         JsonObject root = elem.getAsJsonObject();
         JsonObject model = root.getAsJsonObject("model");
         JsonArray cases = model.getAsJsonArray("cases");
         JsonObject case0 = cases.get(0).getAsJsonObject();
         CinderscapesArmorTrimMaterials.TRIM_MATERIALS.forEach(trim -> {
            JsonObject newCase = case0.deepCopy();
            newCase.addProperty("when", trimMaterialId(trim).toString());
            newCase.getAsJsonObject("model").addProperty("model", itemModelId(armor, armorMaterial, trim).toString());
            cases.add(newCase);
         });
      });
   }

   private static void registerAddTrimsToAtlas(String name) {
      String eventName = "cinderscapes:add_trims_to_" + name + "_atlas";
      Index eventIndex = new Index(Identifier.withDefaultNamespace("atlases/" + name), 0);
      Mixson.registerEvent(1000, Lifetime.PERSISTENT, ErrorPolicy.THROW, eventName, eventIndex::idEquals, context -> {
         JsonElement elem = (JsonElement)context.getFile();
         JsonObject root = elem.getAsJsonObject();
         JsonArray sources = root.getAsJsonArray("sources");

         for (int i = 0; i < sources.size(); i++) {
            JsonObject source = sources.get(i).getAsJsonObject();
            if ("minecraft:paletted_permutations".equals(source.getAsJsonPrimitive("type").getAsString())) {
               JsonObject permutations = source.getAsJsonObject("permutations");
               CinderscapesArmorTrimMaterials.TRIM_MATERIALS.forEach(trim -> permutations.addProperty(trim, paletteId(trim).toString()));
               break;
            }
         }
      });
   }

   private static Identifier trimMaterialId(String trim) {
      return Identifier.fromNamespaceAndPath("cinderscapes", trim);
   }

   private static Identifier itemModelId(String armor, String armorMaterial, String trim) {
      return Identifier.fromNamespaceAndPath("cinderscapes", "item/" + armorMaterial + "_" + armor + "_" + trim + "_trim");
   }

   private static Identifier paletteId(String trim) {
      return Identifier.fromNamespaceAndPath("cinderscapes", "trims/color_palettes/" + trim);
   }
}
