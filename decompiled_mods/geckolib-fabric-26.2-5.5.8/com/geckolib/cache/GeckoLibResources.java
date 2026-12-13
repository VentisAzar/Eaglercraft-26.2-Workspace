package com.geckolib.cache;

import com.geckolib.GeckoLibConstants;
import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.loader.GeckoLibGsonLoader;
import com.geckolib.loading.loader.GeckoLibLoader;
import com.geckolib.loading.math.MathParser;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import net.minecraft.server.packs.resources.PreparableReloadListener.StateKey;
import org.apache.commons.lang3.function.TriFunction;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public final class GeckoLibResources implements PreparableReloadListener {
   public static final Identifier RELOAD_LISTENER_ID = GeckoLibConstants.id("geckolib_resources");
   public static final Identifier ANIMATIONS_PATH = GeckoLibConstants.id("geckolib/animations");
   public static final Identifier MODELS_PATH = GeckoLibConstants.id("geckolib/models");
   public static final Pattern SUFFIX_STRIPPER = Pattern.compile("((\\.geo)|((\\.animation)s?))?(\\.json)$");
   public static final Pattern PREFIX_STRIPPER = Pattern.compile("^(geckolib/)((animations/)|(models/))?");
   public static final StateKey<GeckoLibResources.PendingResources> STATE_KEY = new StateKey();
   private static Pair<GeckoLibLoader.Predicate, GeckoLibLoader<?>>[] LOADERS = new Pair[]{
      Pair.of((GeckoLibLoader.Predicate)(var0, var1) -> true, new GeckoLibGsonLoader())
   };
   private static final Set<String> SUPPORTED_FILE_TYPES = ObjectArraySet.of("json");
   private static BakedAnimationCache ANIMATIONS = new BakedAnimationCache(Collections.emptyMap());
   private static BakedModelCache MODELS = new BakedModelCache(Collections.emptyMap());

   public static BakedAnimationCache getBakedAnimations() {
      return ANIMATIONS;
   }

   public static BakedModelCache getBakedModels() {
      return MODELS;
   }

   @Internal
   public static void addLoader(GeckoLibLoader.Predicate predicate, GeckoLibLoader<?> loader) {
      Pair<GeckoLibLoader.Predicate, GeckoLibLoader<?>>[] copy = new Pair[LOADERS.length + 1];
      copy[0] = Pair.of(predicate, loader);
      System.arraycopy(LOADERS, 0, copy, 1, LOADERS.length);
      LOADERS = copy;
      Collections.addAll(SUPPORTED_FILE_TYPES, loader.supportedExtensions());
      GeckoLibConstants.LOGGER.info("Added custom resource loader {}", loader.getClass().getSimpleName());
   }

   public void prepareSharedState(SharedState sharedState) {
      sharedState.set(STATE_KEY, new GeckoLibResources.PendingResources());
   }

   @Internal
   public CompletableFuture<Void> reload(SharedState sharedState, Executor prepExecutor, PreparationBarrier preparationBarrier, Executor applicationExecutor) {
      ResourceManager resourceManager = sharedState.resourceManager();
      GeckoLibResources.PendingResources pending = (GeckoLibResources.PendingResources)sharedState.get(STATE_KEY);
      MathParser mathParser = MathParser.createWithDeduplication();
      return CompletableFuture.allOf(loadModels(prepExecutor, resourceManager, pending), loadAnimations(prepExecutor, resourceManager, pending, mathParser))
         .thenCompose(preparationBarrier::wait)
         .thenRunAsync(() -> applyResources(pending), applicationExecutor);
   }

   private static CompletableFuture<Map<Identifier, BakedAnimations>> loadAnimations(
      Executor executor, ResourceManager resourceManager, GeckoLibResources.PendingResources pendingResources, MathParser mathParser
   ) {
      return bakeAllResources(
            executor,
            resourceManager,
            ANIMATIONS_PATH.getPath(),
            GeckoLibLoader::deserializeGeckoLibAnimationFile,
            (loader, resourcePath, raw) -> loader.bakeGeckoLibAnimationsFile(resourcePath, raw, mathParser),
            () -> null
         )
         .whenComplete((map, err) -> pendingResources.complete(map, err, GeckoLibResources.PendingResources::animations));
   }

   private static CompletableFuture<Map<Identifier, BakedGeoModel>> loadModels(
      Executor executor, ResourceManager resourceManager, GeckoLibResources.PendingResources pendingResources
   ) {
      return bakeAllResources(
            executor, resourceManager, MODELS_PATH.getPath(), GeckoLibLoader::deserializeGeckoLibModelFile, GeckoLibLoader::bakeGeckoLibModelFile, () -> null
         )
         .whenComplete((map, err) -> pendingResources.complete(map, err, GeckoLibResources.PendingResources::models));
   }

   private static <UNBAKED, BAKED> CompletableFuture<Map<Identifier, BAKED>> bakeAllResources(
      Executor executor,
      ResourceManager resourceManager,
      String rootPath,
      TriFunction<GeckoLibLoader<UNBAKED>, Identifier, Resource, UNBAKED> deserializer,
      TriFunction<GeckoLibLoader<UNBAKED>, Identifier, UNBAKED, BAKED> bakery,
      Supplier<@Nullable BAKED> onException
   ) {
      return CompletableFuture.<Map>supplyAsync(() -> resourceManager.listResources(rootPath, GeckoLibResources::isFileTypeSupported), executor)
         .thenCompose(resources -> {
            List<CompletableFuture<Pair<Identifier, BAKED>>> tasks = new ObjectArrayList(resources.size());
            resources.forEach((path, resource) -> tasks.add(bakeResource(executor, path, resource, deserializer, bakery, onException)));
            return CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0])).thenApply(var2x -> {
               Set<Identifier> uniqueResources = new ObjectOpenHashSet(tasks.size());
               return tasks.stream().map(CompletableFuture::join).filter(Objects::nonNull).collect(Collectors.filtering(pair -> {
                  if (uniqueResources.add((Identifier)pair.left())) {
                     return true;
                  }

                  GeckoLibConstants.LOGGER.error("Found duplicate GeckoLib resource in {}: {}", rootPath, pair.left());
                  return false;
               }, Collectors.toUnmodifiableMap(Pair::left, Pair::right)));
            });
         });
   }

   private static <UNBAKED, BAKED> CompletableFuture<@Nullable Pair<Identifier, BAKED>> bakeResource(
      Executor executor,
      Identifier path,
      Resource resource,
      TriFunction<GeckoLibLoader<UNBAKED>, Identifier, Resource, UNBAKED> deserializer,
      TriFunction<GeckoLibLoader<UNBAKED>, Identifier, UNBAKED, BAKED> bakery,
      Supplier<@Nullable BAKED> onException
   ) {
      return CompletableFuture.<GeckoLibLoader<?>>supplyAsync(() -> findLoaderForFile(path, resource), executor)
         .thenApply(loader -> Pair.of(stripPrefixAndSuffix(path), bakery.apply(loader, path, deserializer.apply(loader, path, resource))))
         .exceptionally(ex -> {
            BAKED replacement = onException.get();
            ex = ex instanceof CompletionException completionException && completionException.getCause() != null ? completionException.getCause() : ex;
            GeckoLibConstants.LOGGER.error("Error loading resource: {}", path, ex);
            return replacement == null ? null : Pair.of(stripPrefixAndSuffix(path), replacement);
         });
   }

   private static GeckoLibLoader<?> findLoaderForFile(Identifier id, Resource resource) {
      if (LOADERS.length > 1) {
         for (Pair<GeckoLibLoader.Predicate, GeckoLibLoader<?>> entry : LOADERS) {
            GeckoLibLoader<?> loader = (GeckoLibLoader<?>)entry.second();
            if (anyExtensionMatches(id.getPath(), Arrays.asList(loader.supportedExtensions()))
               && ((GeckoLibLoader.Predicate)entry.first()).shouldHandle(id, resource)) {
               return (GeckoLibLoader<?>)entry.second();
            }
         }
      }

      return (GeckoLibLoader<?>)LOADERS[LOADERS.length - 1].second();
   }

   public static Identifier stripPrefixAndSuffix(Identifier path) {
      String newPath = path.getPath();
      Matcher prefixMatcher = PREFIX_STRIPPER.matcher(newPath);
      newPath = prefixMatcher.find() ? newPath.substring(prefixMatcher.end()) : newPath;
      Matcher suffixMatcher = SUFFIX_STRIPPER.matcher(newPath);
      newPath = suffixMatcher.find() ? newPath.substring(0, suffixMatcher.start()) : newPath;
      return newPath.length() == path.getPath().length() ? path : path.withPath(newPath);
   }

   private static void applyResources(GeckoLibResources.PendingResources resources) {
      MODELS = new BakedModelCache(resources.models.join());
      ANIMATIONS = new BakedAnimationCache(resources.animations.join());
      GeckoLibConstants.LOGGER.info("Loaded {} models and {} animations from resources", MODELS.size(), ANIMATIONS.size());
   }

   private static boolean isFileTypeSupported(Identifier resourcePath) {
      String path = resourcePath.getPath();
      return SUPPORTED_FILE_TYPES.size() <= 3
         ? anyExtensionMatches(path, SUPPORTED_FILE_TYPES)
         : SUPPORTED_FILE_TYPES.contains(path.substring(path.lastIndexOf(46) + 1));
   }

   private static boolean anyExtensionMatches(String path, Iterable<String> extensions) {
      for (String extension : extensions) {
         if (path.endsWith("." + extension)) {
            return true;
         }
      }

      return false;
   }

   public record PendingResources(CompletableFuture<Map<Identifier, BakedGeoModel>> models, CompletableFuture<Map<Identifier, BakedAnimations>> animations) {
      public PendingResources() {
         this(new CompletableFuture<>(), new CompletableFuture<>());
      }

      public <T extends Map<Identifier, ? extends Object>> void complete(
         @Nullable T map, @Nullable Throwable error, Function<GeckoLibResources.PendingResources, CompletableFuture<T>> target
      ) {
         CompletableFuture<T> future = target.apply(this);
         if (map != null) {
            future.complete(map);
         } else {
            future.completeExceptionally(error);
         }
      }
   }
}
