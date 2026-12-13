package com.geckolib.object;

import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.model.Model;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface VanillaModelModifier<S, T extends Model<? super S>> {
   void setupAnim(T var1);

   void postRenderReset(T var1);

   static <S extends GeoRenderState, T extends Model<? super S>> VanillaModelModifier<S, T> ofSetupOnly(Consumer<T> setup) {
      return of(setup, var0x -> {});
   }

   static <S extends GeoRenderState, T extends Model<? super S>> VanillaModelModifier<S, T> of(final Consumer<T> setup, final Consumer<T> reset) {
      return new VanillaModelModifier<S, T>() {
         @Override
         public void setupAnim(T model) {
            setup.accept(model);
         }

         @Override
         public void postRenderReset(T model) {
            reset.accept(model);
         }
      };
   }

   static <S extends GeoRenderState, T extends Model<? super S>> void addModifierToState(S renderState, T model, VanillaModelModifier<S, T> modifier) {
      Map<Model<?>, List<VanillaModelModifier<?, ?>>> modifiers;
      if (renderState.hasGeckolibData(DataTickets.VANILLA_MODEL_MODIFIERS)) {
         modifiers = renderState.getGeckolibData((DataTicket<Map<Model<?>, List<VanillaModelModifier<?, ?>>>>)DataTickets.VANILLA_MODEL_MODIFIERS);
      } else {
         renderState.addGeckolibData(DataTickets.VANILLA_MODEL_MODIFIERS, modifiers = new Reference2ObjectArrayMap());
      }

      modifiers.computeIfAbsent(model, var0x -> new ObjectArrayList()).add(modifier);
   }

   @Internal
   static <S extends GeoRenderState, M extends Model<? super S>> void runModifierSetup(M model, S renderState) {
      for (VanillaModelModifier<S, M> runnable : renderState.getOrDefaultGeckolibData(DataTickets.VANILLA_MODEL_MODIFIERS, Map.of())
         .getOrDefault(model, List.of())) {
         runnable.setupAnim(model);
      }
   }

   @Internal
   static <S extends GeoRenderState, M extends Model<? super S>> void runModifierCleanup(M model, S renderState) {
      for (VanillaModelModifier<S, M> runnable : renderState.getOrDefaultGeckolibData(DataTickets.VANILLA_MODEL_MODIFIERS, Map.of())
         .getOrDefault(model, List.of())) {
         runnable.postRenderReset(model);
      }
   }
}
