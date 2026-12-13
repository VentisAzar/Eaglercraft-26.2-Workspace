package dev.isxander.controlify.config.dto.dfu.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import dev.isxander.controlify.config.dto.dfu.ControlifyTypeReferences;
import java.util.LinkedHashMap;
import java.util.Map;

public final class GeneratedBindingIdsFix extends DataFix {
   private static final String OLD_NAMESPACE = "fabric-key-binding-api-v1:";
   private static final String NEW_NAMESPACE = "controlify_modded:";

   public GeneratedBindingIdsFix(Schema outputSchema) {
      super(outputSchema, true);
   }

   protected TypeRewriteRule makeRule() {
      Type<?> profileType = this.getInputSchema().getType(ControlifyTypeReferences.PROFILE_CONFIG);
      return this.fixTypeEverywhereTyped(
         "Controlify: migrate generated binding IDs", profileType, typed -> typed.update(DSL.remainderFinder(), this::rewriteProfile)
      );
   }

   private <T> Dynamic<T> rewriteProfile(Dynamic<T> root) {
      return root.update(
         "input",
         input -> input.update("bindings", this::rewriteBindings).update("radial_menu", radialMenu -> radialMenu.update("actions", this::rewriteRadialActions))
      );
   }

   private <T> Dynamic<T> rewriteBindings(Dynamic<T> bindings) {
      return bindings.getMapValues().result().map(entries -> this.rewriteBindings(bindings, (Map<Dynamic<T>, Dynamic<T>>)entries)).orElse(bindings);
   }

   private <T> Dynamic<T> rewriteBindings(Dynamic<T> bindings, Map<Dynamic<T>, Dynamic<T>> entries) {
      LinkedHashMap<Dynamic<T>, Dynamic<T>> rewritten = new LinkedHashMap<>();
      entries.forEach((key, value) -> {
         if (!this.isLegacyId((Dynamic<?>)key)) {
            rewritten.put((Dynamic<T>)key, (Dynamic<T>)value);
         }
      });
      entries.forEach((key, value) -> {
         if (this.isLegacyId((Dynamic<?>)key)) {
            rewritten.putIfAbsent(this.rewriteId((Dynamic<T>)key), (Dynamic<T>)value);
         }
      });
      return bindings.createMap(rewritten);
   }

   private <T> Dynamic<T> rewriteRadialActions(Dynamic<T> actions) {
      return actions.asStreamOpt().result().map(stream -> actions.createList(stream.map(this::rewriteId))).orElse(actions);
   }

   private boolean isLegacyId(Dynamic<?> value) {
      return value.asString().result().map(id -> id.startsWith("fabric-key-binding-api-v1:")).orElse(false);
   }

   private <T> Dynamic<T> rewriteId(Dynamic<T> value) {
      return value.asString()
         .result()
         .filter(id -> id.startsWith("fabric-key-binding-api-v1:"))
         .map(id -> value.createString("controlify_modded:" + id.substring("fabric-key-binding-api-v1:".length())))
         .orElse(value);
   }
}
