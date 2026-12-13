package mezz.jei.library.load;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class PluginCallerTimer implements AutoCloseable {
   private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
   private @Nullable PluginCallerTimerRunnable runnable;

   public PluginCallerTimer() {
      this.executor.scheduleAtFixedRate(this::run, 100L, 100L, TimeUnit.MILLISECONDS);
   }

   private synchronized void run() {
      if (this.runnable != null) {
         this.runnable.check();
      }
   }

   public synchronized void begin(String title, Identifier pluginUid) {
      this.runnable = new PluginCallerTimerRunnable(title, pluginUid);
   }

   public synchronized void end() {
      if (this.runnable != null) {
         this.runnable.stop();
         this.runnable = null;
      }
   }

   @Override
   public void close() {
      this.executor.shutdown();
   }
}
