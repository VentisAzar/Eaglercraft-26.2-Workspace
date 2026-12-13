package eu.pb4.placeholders.api;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public record Placeholder<Ctx, T>(Identifier identifier, ArgumentParser<T> argumentParser, Placeholder.Handler<Ctx, T> handler) {
   public PlaceholderResult onPlaceholderRequest(Ctx context, @Nullable String argument) {
      return this.handler.onPlaceholderRequest(context, this.argumentParser.parseArgument(argument));
   }

   public Placeholder.ArgumentedHandler<Ctx, T> withArgument(T argument) {
      return new Placeholder.ArgumentedHandler<>(this, argument);
   }

   public Placeholder.ArgumentedHandler<Ctx, T> withParsedArgument(@Nullable String argument) {
      return new Placeholder.ArgumentedHandler<>(this, this.argumentParser.parseArgument(argument));
   }

   public Placeholder<Ctx, T> withId(Identifier identifier) {
      return new Placeholder<>(identifier, this.argumentParser, this.handler);
   }

   public record ArgumentedHandler<Ctx, T>(Placeholder<Ctx, T> placeholder, T argument) {
      public PlaceholderResult onPlaceholderRequest(Ctx context) {
         return this.placeholder.handler.onPlaceholderRequest(context, this.argument);
      }
   }

   @FunctionalInterface
   public interface Handler<Ctx, ArgType> {
      Placeholder.Handler<?, ?> EMPTY = (ctx, arg) -> PlaceholderResult.invalid();

      PlaceholderResult onPlaceholderRequest(Ctx var1, ArgType var2);
   }
}
