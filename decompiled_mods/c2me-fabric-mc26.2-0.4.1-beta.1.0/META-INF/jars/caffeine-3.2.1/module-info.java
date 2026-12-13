import org.jspecify.annotations.NullMarked;

@NullMarked
module com.github.benmanes.caffeine {
   requires static com.google.errorprone.annotations;
   requires static org.jspecify;

   exports com.github.benmanes.caffeine.cache;
   exports com.github.benmanes.caffeine.cache.stats;
}
