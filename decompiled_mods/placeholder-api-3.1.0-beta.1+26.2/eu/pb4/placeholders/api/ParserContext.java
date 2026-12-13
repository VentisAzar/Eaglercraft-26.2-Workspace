package eu.pb4.placeholders.api;

import eu.pb4.placeholders.api.node.parent.DynamicShadowNode;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup.Provider;
import org.jspecify.annotations.Nullable;

public final class ParserContext {
   private Map<ParserContext.Key<?>, Object> map;
   private boolean copyOnWrite;
   private boolean hasNodeContext;

   private ParserContext(Map<ParserContext.Key<?>, Object> map, boolean copyOnWrite, boolean hasNodeContext) {
      this.map = map;
      this.copyOnWrite = copyOnWrite;
      this.hasNodeContext = hasNodeContext;
   }

   public static ParserContext of() {
      return new ParserContext(new HashMap<>(), false, false);
   }

   public static <T> ParserContext of(ParserContext.Key<T> key, T object) {
      return of().with(key, object);
   }

   public <T> ParserContext with(ParserContext.Key<T> key, T object) {
      if (this.map.get(key) == object) {
         return this;
      }

      if (this.copyOnWrite) {
         this.map = new HashMap<>(this.map);
         this.copyOnWrite = false;
      }

      if (object == null) {
         this.map.remove(key);
      } else {
         this.map.put(key, object);
      }

      this.hasNodeContext = this.hasNodeContext | key.nodeContext();
      return this;
   }

   public <T> @Nullable T get(ParserContext.Key<T> key) {
      return (T)this.map.get(key);
   }

   public <T> T getOrElse(ParserContext.Key<T> key, T defaultValue) {
      return (T)this.map.getOrDefault(key, defaultValue);
   }

   public <T> T getOrElse(ParserContext.Key<T> key, Supplier<T> defaultValue) {
      T x = (T)this.map.get(key);
      return x == null ? defaultValue.get() : x;
   }

   public <T> T getOrThrow(ParserContext.Key<T> key) {
      return Objects.requireNonNull((T)this.map.get(key));
   }

   public boolean contains(ParserContext.Key<?> key) {
      return this.map.containsKey(key);
   }

   public ParserContext copy() {
      this.copyOnWrite = true;
      return new ParserContext(this.map, true, this.hasNodeContext);
   }

   public ParserContext copyWithoutNodeContext() {
      if (this.hasNodeContext) {
         HashMap<ParserContext.Key<?>, Object> map = new HashMap<>();

         for (ParserContext.Key<?> key : this.map.keySet()) {
            if (!key.nodeContext()) {
               map.put(key, this.map.get(key));
            }
         }

         return new ParserContext(map, false, false);
      } else {
         return this.copy();
      }
   }

   public <T> ParserContext withIfNotSet(ParserContext.Key<T> key, T object) {
      return this.map.containsKey(key) ? this : this.with(key, object);
   }

   public record Key<T>(String key, @Nullable Class<T> type, boolean nodeContext) {
      public static final ParserContext.Key<Boolean> COMPACT_COMPONENT = of("compact_component", Boolean.class);
      public static final ParserContext.Key<Provider> HOLDER_LOOKUP = of("holder_lookup", Provider.class);
      public static final ParserContext.Key<DynamicShadowNode.Transformer> DEFAULT_SHADOW_STYLER = ofNode(
         "default_shadow_styler", DynamicShadowNode.Transformer.class
      );

      public static <T> ParserContext.Key<T> of(String key, T type) {
         return new ParserContext.Key<>(key, (Class<T>)type.getClass(), false);
      }

      public static <T> ParserContext.Key<T> of(String key, Class<T> type) {
         return new ParserContext.Key<>(key, type, false);
      }

      public static <T> ParserContext.Key<T> of(String key) {
         return new ParserContext.Key<>(key, null, false);
      }

      public static <T> ParserContext.Key<T> ofNode(String key, T type) {
         return new ParserContext.Key<>(key, (Class<T>)type.getClass(), true);
      }

      public static <T> ParserContext.Key<T> ofNode(String key, Class<T> type) {
         return new ParserContext.Key<>(key, type, true);
      }

      public static <T> ParserContext.Key<T> ofNode(String key) {
         return new ParserContext.Key<>(key, null, true);
      }
   }
}
