package com.geckolib.constant.dataticket;

import com.geckolib.renderer.base.GeoRenderState;
import com.google.common.reflect.TypeToken;
import it.unimi.dsi.fastutil.Pair;
import java.lang.reflect.Type;
import java.util.function.Function;

public final class OverridingDataTicket<D, C> extends DataTicket<D> {
   private final Class<C> overriddenClass;
   private final Function<C, D> valueExtractor;

   private OverridingDataTicket(String id, Type dataType, Class<C> overriddenClass, Function<C, D> valueExtractor) {
      super(id, dataType);
      this.overriddenClass = overriddenClass;
      this.valueExtractor = valueExtractor;
   }

   public Class<C> getOverriddenClass() {
      return this.overriddenClass;
   }

   public Function<C, D> getValueExtractor() {
      return this.valueExtractor;
   }

   public <R extends GeoRenderState> boolean canExtractFrom(R renderState) {
      return this.overriddenClass.isAssignableFrom(renderState.getClass());
   }

   public D extractFrom(C renderState) {
      return this.valueExtractor.apply(renderState);
   }

   public static <D, C> OverridingDataTicket<D, C> create(String id, Class<? extends D> objectType, Class<C> overriddenClass, Function<C, D> valueExtractor) {
      return create(id, TypeToken.of(objectType), overriddenClass, valueExtractor);
   }

   public static <D, C> OverridingDataTicket<D, C> create(String id, TypeToken<D> typeToken, Class<C> overriddenClass, Function<C, D> valueExtractor) {
      return (OverridingDataTicket<D, C>)IDENTITY_CACHE.computeIfAbsent(
         Pair.of(typeToken.getType(), id), var4 -> new OverridingDataTicket<>(id, typeToken.getType(), overriddenClass, valueExtractor)
      );
   }
}
