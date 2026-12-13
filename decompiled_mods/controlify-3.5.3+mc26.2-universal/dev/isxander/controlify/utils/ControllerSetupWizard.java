package dev.isxander.controlify.utils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.screens.Screen;

public class ControllerSetupWizard {
   private final Deque<ControllerSetupWizard.Stage> stages = new ArrayDeque<>();
   private final List<Screen> screens = new ArrayList<>();

   public void addStage(Supplier<Boolean> enabled, ControllerSetupWizard.ScreenCreator screenCreator) {
      this.stages.add(new ControllerSetupWizard.Stage(enabled, screenCreator));
   }

   public void addStage(ControllerSetupWizard.ScreenCreator screenCreator) {
      this.addStage(() -> true, screenCreator);
   }

   public Screen start(Screen resultantScreen) {
      Screen prevScreen = resultantScreen;

      while (!this.stages.isEmpty()) {
         ControllerSetupWizard.Stage stage = this.stages.pollLast();
         if (stage.enabled().get()) {
            Screen screen = stage.screenCreator().createWizardScreen(prevScreen);
            if (screen != null) {
               prevScreen = screen;
               this.screens.add(screen);
            }
         }
      }

      return prevScreen;
   }

   public boolean isDone() {
      Screen screen = MinecraftUtil.getScreen();
      return screen == null || this.screens.stream().noneMatch(resultantScreen -> resultantScreen == screen);
   }

   public interface ScreenCreator {
      Screen createWizardScreen(Screen nextScreen);
   }

   private record Stage(Supplier<Boolean> enabled, ControllerSetupWizard.ScreenCreator screenCreator) {
   }
}
