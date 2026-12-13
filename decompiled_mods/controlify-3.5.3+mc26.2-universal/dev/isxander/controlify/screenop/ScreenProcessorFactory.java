package dev.isxander.controlify.screenop;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;

public final class ScreenProcessorFactory {
   private static final Map<Class<? extends Screen>, ScreenProcessorFactory.Factory<?>> factories = new Object2ObjectOpenHashMap();

   private ScreenProcessorFactory() {
   }

   public static <T extends Screen> ScreenProcessor<? super T> createForScreen(T screen) {
      Class<? extends Screen> screenClass = (Class<? extends Screen>)screen.getClass();

      while (!factories.containsKey(screenClass) && screenClass != Screen.class) {
         screenClass = (Class<? extends Screen>)screenClass.getSuperclass();
      }

      return (ScreenProcessor<? super T>)((ScreenProcessorFactory.Factory<T>)factories.getOrDefault(screenClass, ScreenProcessorFactory::createDefault))
         .apply(screen);
   }

   public static <T extends Screen> void registerProvider(Class<T> screenClass, ScreenProcessorFactory.Factory<T> factory) {
      factories.put(screenClass, factory);
   }

   private static <T extends Screen> ScreenProcessor<T> createDefault(T screen) {
      return new ScreenProcessor<>(screen);
   }

   public interface Factory<T extends Screen> extends Function<T, ScreenProcessor<? super T>> {
   }
}
