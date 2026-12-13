package eu.pb4.placeholders.api.parsers.tag;

import eu.pb4.placeholders.impl.textparser.tagreg.SimpleTagRegistry;
import eu.pb4.placeholders.impl.textparser.tagreg.WrappingTagRegistry;
import java.util.List;
import org.jspecify.annotations.Nullable;

public interface TagRegistry {
   TagRegistry DEFAULT = SimpleTagRegistry.DEFAULT;
   TagRegistry SAFE = SimpleTagRegistry.SAFE;

   static TagRegistry create() {
      return new SimpleTagRegistry(false);
   }

   static TagRegistry.Builder builder() {
      return new TagRegistry.Builder(create());
   }

   static TagRegistry copyDefault() {
      return DEFAULT.copy();
   }

   static TagRegistry.Builder builderCopyDefault() {
      return new TagRegistry.Builder(copyDefault());
   }

   static TagRegistry copySafe() {
      return SAFE.copy();
   }

   static TagRegistry.Builder builderCopySafe() {
      return new TagRegistry.Builder(copySafe());
   }

   static TagRegistry createDefault() {
      return WrappingTagRegistry.of(DEFAULT);
   }

   static TagRegistry.Builder builderWithDefault() {
      return new TagRegistry.Builder(createDefault());
   }

   static TagRegistry createSafe() {
      return WrappingTagRegistry.of(SAFE);
   }

   static TagRegistry.Builder builderWithSafe() {
      return new TagRegistry.Builder(createSafe());
   }

   static void registerDefault(TextTag tag) {
      SimpleTagRegistry.DEFAULT.register(tag);
      if (tag.userSafe()) {
         SimpleTagRegistry.SAFE.register(tag);
      }
   }

   void register(TextTag var1);

   void remove(TextTag var1);

   TagRegistry copy();

   @Nullable TextTag getTag(String var1);

   List<TextTag> getTags();

   boolean isGlobal();

   final class Builder {
      private final TagRegistry registry;

      Builder(TagRegistry tagRegistry) {
         this.registry = tagRegistry;
      }

      public TagRegistry.Builder add(TextTag tag) {
         this.registry.register(tag);
         return this;
      }

      public TagRegistry.Builder remove(TextTag tag) {
         this.registry.remove(tag);
         return this;
      }

      public TagRegistry.Builder remove(String tag) {
         this.registry.remove(this.registry.getTag(tag));
         return this;
      }

      public TagRegistry.Builder copy(TagRegistry registry) {
         registry.getTags().forEach(this.registry::register);
         return this;
      }

      public TagRegistry build() {
         return this.registry;
      }
   }
}
