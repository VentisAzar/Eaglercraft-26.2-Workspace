package eu.pb4.placeholders.api;

import com.google.common.collect.ImmutableMap;
import eu.pb4.placeholders.api.client.ClientPlaceholders;
import eu.pb4.placeholders.api.parsers.NodeParser;
import eu.pb4.placeholders.api.parsers.TagLikeParser;
import eu.pb4.placeholders.impl.LoaderUtil;
import eu.pb4.placeholders.impl.placeholder.builtin.PlayerPlaceholders;
import eu.pb4.placeholders.impl.placeholder.builtin.ServerPlaceholders;
import eu.pb4.placeholders.impl.placeholder.builtin.WorldPlaceholders;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class Placeholders {
   private static final HashMap<Identifier, Placeholder<PlaceholderContext, ?>> COMMON_PLACEHOLDERS = new HashMap<>();
   private static final HashMap<Identifier, Placeholder<ServerPlaceholderContext, ?>> SERVER_PLACEHOLDERS = new HashMap<>();
   public static final Placeholders.PlaceholderGetter<ServerPlaceholderContext> SERVER_PLACEHOLDER_GETTER = placeholder -> getServerPlaceholder(
      Identifier.tryParse(placeholder)
   );
   public static final Placeholders.PlaceholderGetter<PlaceholderContext> COMMON_PLACEHOLDER_GETTER = placeholder -> getCommonPlaceholder(
      Identifier.tryParse(placeholder)
   );
   public static final NodeParser SERVER_PLACEHOLDER_PARSER = TagLikeParser.placeholder(
      TagLikeParser.PLACEHOLDER, ServerPlaceholderContext.SERVER_KEY, SERVER_PLACEHOLDER_GETTER
   );
   public static final NodeParser COMMON_PLACEHOLDER_PARSER = TagLikeParser.placeholder(
      TagLikeParser.PLACEHOLDER, ServerPlaceholderContext.COMMON_KEY, COMMON_PLACEHOLDER_GETTER
   );
   private static final List<Placeholders.PlaceholderListChangedCallback> SERVER_CHANGED_CALLBACKS = new ArrayList<>();
   private static final List<Placeholders.PlaceholderListChangedCallback> COMMON_CHANGED_CALLBACKS = new ArrayList<>();

   public static PlaceholderResult parseServerPlaceholder(Identifier identifier, String argument, ServerPlaceholderContext context) {
      Placeholder<ServerPlaceholderContext, ?> placeholder = getServerPlaceholder(identifier);
      return placeholder != null ? placeholder.onPlaceholderRequest(context, argument) : PlaceholderResult.invalid("Placeholder doesn't exist!");
   }

   public static PlaceholderResult parseCommonPlaceholder(Identifier identifier, String argument, PlaceholderContext context) {
      Placeholder<PlaceholderContext, ?> placeholder = getCommonPlaceholder(identifier);
      return placeholder != null ? placeholder.onPlaceholderRequest(context, argument) : PlaceholderResult.invalid("Placeholder doesn't exist!");
   }

   public static @Nullable Placeholder<PlaceholderContext, ?> getCommonPlaceholder(Identifier identifier) {
      return COMMON_PLACEHOLDERS.get(identifier);
   }

   public static @Nullable Placeholder<ServerPlaceholderContext, ?> getServerPlaceholder(Identifier identifier) {
      return SERVER_PLACEHOLDERS.get(identifier);
   }

   public static <T> void registerServer(Identifier identifier, Placeholder.Handler<ServerPlaceholderContext, String> handler) {
      registerServer(identifier, ArgumentParser.STRING, handler);
   }

   public static <T> void registerServer(Identifier identifier, ArgumentParser<T> argumentParser, Placeholder.Handler<ServerPlaceholderContext, T> handler) {
      registerServer(new Placeholder<>(identifier, argumentParser, handler));
   }

   public static void registerServer(Placeholder<ServerPlaceholderContext, ?> placeholder) {
      SERVER_PLACEHOLDERS.put(placeholder.identifier(), placeholder);

      for (Placeholders.PlaceholderListChangedCallback e : SERVER_CHANGED_CALLBACKS) {
         e.onPlaceholderListChange(placeholder.identifier(), false);
      }
   }

   public static <T> void registerCommon(Identifier identifier, Placeholder.Handler<PlaceholderContext, String> handler) {
      registerCommon(identifier, ArgumentParser.STRING, handler);
   }

   public static <T> void registerCommon(Identifier identifier, ArgumentParser<T> argumentParser, Placeholder.Handler<PlaceholderContext, T> handler) {
      registerCommon(new Placeholder<>(identifier, argumentParser, handler));
   }

   public static void registerCommon(Placeholder<PlaceholderContext, ?> placeholder) {
      COMMON_PLACEHOLDERS.put(placeholder.identifier(), placeholder);

      for (Placeholders.PlaceholderListChangedCallback e : COMMON_CHANGED_CALLBACKS) {
         e.onPlaceholderListChange(placeholder.identifier(), false);
      }

      if (!SERVER_PLACEHOLDERS.containsKey(placeholder.identifier())) {
         registerServer(placeholder);
      }

      if (LoaderUtil.IS_CLIENT) {
         ClientPlaceholders.registerClient(placeholder);
      }
   }

   public static ImmutableMap<Identifier, Placeholder<PlaceholderContext, ?>> getCommonPlaceholders() {
      return ImmutableMap.copyOf(COMMON_PLACEHOLDERS);
   }

   public static ImmutableMap<Identifier, Placeholder<ServerPlaceholderContext, ?>> getServerPlaceholders() {
      return ImmutableMap.copyOf(SERVER_PLACEHOLDERS);
   }

   public static void registerServerChangeEvent(Placeholders.PlaceholderListChangedCallback callback) {
      SERVER_CHANGED_CALLBACKS.add(callback);
   }

   public static void registerCommonChangeEvent(Placeholders.PlaceholderListChangedCallback callback) {
      COMMON_CHANGED_CALLBACKS.add(callback);
   }

   static {
      PlayerPlaceholders.register();
      ServerPlaceholders.register();
      WorldPlaceholders.register();
   }

   public interface PlaceholderGetter<Ctx> {
      @Nullable Placeholder<Ctx, ?> getPlaceholder(String var1);

      default boolean exists(String placeholder) {
         return this.getPlaceholder(placeholder) != null;
      }

      default Placeholder<Ctx, ?> getPlaceholderOrThrow(String id) {
         Placeholder<Ctx, ?> placeholder = this.getPlaceholder(id);
         if (placeholder == null) {
            throw new RuntimeException("Requested placeholder '" + id + "', but it doesn't exist!");
         } else {
            return placeholder;
         }
      }
   }

   public interface PlaceholderListChangedCallback {
      void onPlaceholderListChange(Identifier var1, boolean var2);
   }
}
