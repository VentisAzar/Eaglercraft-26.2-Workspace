package glitchcore.event;

public abstract class TickEvent extends Event {
   private final TickEvent.Phase phase;

   public TickEvent(TickEvent.Phase phase) {
      this.phase = phase;
   }

   public TickEvent.Phase getPhase() {
      return this.phase;
   }

   public static class Client extends TickEvent {
      public Client(TickEvent.Phase phase) {
         super(phase);
      }
   }

   public static class Level extends TickEvent {
      private final net.minecraft.world.level.Level level;

      public Level(TickEvent.Phase phase, net.minecraft.world.level.Level level) {
         super(phase);
         this.level = level;
      }

      public net.minecraft.world.level.Level getLevel() {
         return this.level;
      }
   }

   public enum Phase {
      START,
      END;
   }
}
