package dev.isxander.controlify.driver.dualsense;

import org.apache.commons.lang3.Validate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public sealed interface DualsenseTriggerEffect
   permits DualsenseTriggerEffect.Off,
   DualsenseTriggerEffect.Feedback,
   DualsenseTriggerEffect.Weapon,
   DualsenseTriggerEffect.Vibration,
   DualsenseTriggerEffect.FeedbackMultiplePosition,
   DualsenseTriggerEffect.FeedbackSlope,
   DualsenseTriggerEffect.VibrationMultiplePosition {
   DualsenseEffectsState.TriggerEffect createState();

   record Feedback(@Range(from = 0L, to = 9L) byte position, @Range(from = 0L, to = 8L) byte strength) implements DualsenseTriggerEffect {
      public Feedback {
         Validate.inclusiveBetween(0L, 9L, position, "Position must be between 0 and 9 inclusive");
         Validate.inclusiveBetween(0L, 8L, strength, "Strength must be between 0 and 8 inclusive");
      }

      @Override
      public DualsenseEffectsState.TriggerEffect createState() {
         if (this.strength <= 0) {
            return DualsenseEffectsState.TriggerEffect.OFF;
         }

         byte forceValue = (byte)(this.strength - 1 & 7);
         int forceZones = 0;
         char activeZones = 0;

         for (int i = this.position; i < 10; i++) {
            forceZones |= forceValue << 3 * i;
            activeZones |= (char)(1 << i);
         }

         return new DualsenseEffectsState.TriggerEffect(
            (byte)33,
            new byte[]{
               (byte)(activeZones & 0xFF),
               (byte)(activeZones >> '\b' & 0xFF),
               (byte)(forceZones & 0xFF),
               (byte)(forceZones >> 8 & 0xFF),
               (byte)(forceZones >> 16 & 0xFF),
               (byte)(forceZones >> 24 & 0xFF)
            }
         );
      }
   }

   record FeedbackMultiplePosition(@Range(from = 0L, to = 9L) byte @NotNull [] strength) implements DualsenseTriggerEffect {
      public FeedbackMultiplePosition {
         Validate.notNull(strength, "Strength array must not be null", new Object[0]);
         Validate.isTrue(strength.length == 10, "Strength array must have 10 elements", new Object[0]);
      }

      @Override
      public DualsenseEffectsState.TriggerEffect createState() {
         boolean allZero = true;

         for (int i = 0; i < 10; i++) {
            allZero &= this.strength[i] == 0;
            Validate.inclusiveBetween(0L, 8L, this.strength[i], "Strength i=%s must be between 0 and 8 inclusive".formatted(i));
         }

         if (!allZero) {
            int forceZones = 0;
            char activeZones = 0;

            for (int i = 0; i < 10; i++) {
               byte strengthValue = this.strength[i];
               if (strengthValue > 0) {
                  byte forceValue = (byte)(strengthValue - 1 & 7);
                  forceZones |= forceValue << 3 * i;
                  activeZones |= (char)(1 << i);
               }
            }

            return new DualsenseEffectsState.TriggerEffect(
               (byte)33,
               new byte[]{
                  (byte)(activeZones & 0xFF),
                  (byte)(activeZones >> '\b' & 0xFF),
                  (byte)(forceZones & 0xFF),
                  (byte)(forceZones >> 8 & 0xFF),
                  (byte)(forceZones >> 16 & 0xFF),
                  (byte)(forceZones >> 24 & 0xFF)
               }
            );
         } else {
            return DualsenseEffectsState.TriggerEffect.OFF;
         }
      }
   }

   record FeedbackSlope(
      @Range(from = 0L, to = 8L) byte startPosition,
      @Range(from = 1L, to = 9L) byte endPosition,
      @Range(from = 1L, to = 8L) byte startStrength,
      @Range(from = 1L, to = 8L) byte endStrength
   ) implements DualsenseTriggerEffect {
      public FeedbackSlope {
         Validate.inclusiveBetween(0L, 8L, startPosition, "Start position must be between 0 and 8 inclusive");
         Validate.inclusiveBetween(startPosition + 1, 9L, endPosition, "End position must be between start+1 and 9 inclusive");
         Validate.inclusiveBetween(1L, 8L, startStrength, "Start strength must be between 1 and 8 inclusive");
         Validate.inclusiveBetween(1L, 8L, endStrength, "End strength must be between 1 and 8 inclusive");
         Validate.isTrue(startPosition < endPosition, "Start strength must be less than end position", new Object[0]);
      }

      @Override
      public DualsenseEffectsState.TriggerEffect createState() {
         byte[] strength = new byte[10];
         float gradient = (float)(this.endStrength - this.startStrength) / (this.endPosition - this.startPosition);

         for (int i = this.startPosition; i < 10; i++) {
            strength[i] = i <= this.endPosition ? (byte)Math.round(this.startStrength + gradient * (i - this.startPosition)) : this.endStrength;
         }

         return new DualsenseTriggerEffect.FeedbackMultiplePosition(strength).createState();
      }
   }

   record Off() implements DualsenseTriggerEffect {
      public static final DualsenseTriggerEffect.Off INSTANCE = new DualsenseTriggerEffect.Off();

      @Override
      public DualsenseEffectsState.TriggerEffect createState() {
         return DualsenseEffectsState.TriggerEffect.OFF;
      }
   }

   record Vibration(@Range(from = 0L, to = 9L) byte position, @Range(from = 0L, to = 8L) byte amplitude, byte frequency) implements DualsenseTriggerEffect {
      public Vibration {
         Validate.inclusiveBetween(0L, 9L, position, "Position must be between 0 and 9 inclusive");
         Validate.inclusiveBetween(0L, 8L, amplitude, "Amplitude must be between 0 and 8 inclusive");
      }

      @Override
      public DualsenseEffectsState.TriggerEffect createState() {
         if (this.amplitude > 0 && this.frequency > 0) {
            byte strengthValue = (byte)(this.amplitude - 1 & 7);
            int amplitudeZones = 0;
            char activeZones = 0;

            for (int i = this.position; i < 10; i++) {
               amplitudeZones |= strengthValue << 3 * i;
               activeZones |= (char)(1 << i);
            }

            return new DualsenseEffectsState.TriggerEffect(
               (byte)38,
               new byte[]{
                  (byte)(activeZones & 0xFF),
                  (byte)(activeZones >> '\b' & 0xFF),
                  (byte)(amplitudeZones & 0xFF),
                  (byte)(amplitudeZones >> 8 & 0xFF),
                  (byte)(amplitudeZones >> 16 & 0xFF),
                  (byte)(amplitudeZones >> 24 & 0xFF),
                  0,
                  0,
                  this.frequency
               }
            );
         } else {
            return DualsenseEffectsState.TriggerEffect.OFF;
         }
      }
   }

   record VibrationMultiplePosition(byte frequency, @Range(from = 0L, to = 8L) byte @NotNull [] amplitude) implements DualsenseTriggerEffect {
      public VibrationMultiplePosition {
         Validate.notNull(amplitude, "Amplitude array must not be null", new Object[0]);
         Validate.isTrue(amplitude.length == 10, "Amplitude array must have 10 elements", new Object[0]);
      }

      @Override
      public DualsenseEffectsState.TriggerEffect createState() {
         if (this.frequency > 0) {
            boolean allZero = true;

            for (int i = 0; i < 10; i++) {
               allZero &= this.amplitude[i] == 0;
               Validate.inclusiveBetween(0L, 8L, this.amplitude[i], "Amplitude i=%s must be between 0 and 8 inclusive".formatted(i));
            }

            if (!allZero) {
               int strengthZones = 0;
               char activeZones = 0;

               for (int i = 0; i < 10; i++) {
                  byte amplitudeValue = this.amplitude[i];
                  if (amplitudeValue > 0) {
                     byte strengthValue = (byte)(amplitudeValue - 1 & 7);
                     strengthZones |= strengthValue << 3 * i;
                     activeZones |= (char)(1 << i);
                  }
               }

               return new DualsenseEffectsState.TriggerEffect(
                  (byte)38,
                  new byte[]{
                     (byte)(activeZones & 0xFF),
                     (byte)(activeZones >> '\b' & 0xFF),
                     (byte)(strengthZones & 0xFF),
                     (byte)(strengthZones >> 8 & 0xFF),
                     (byte)(strengthZones >> 16 & 0xFF),
                     (byte)(strengthZones >> 24 & 0xFF),
                     0,
                     0,
                     this.frequency
                  }
               );
            }
         }

         return DualsenseEffectsState.TriggerEffect.OFF;
      }
   }

   record Weapon(@Range(from = 2L, to = 7L) byte startPosition, @Range(from = 3L, to = 8L) byte endPosition, @Range(from = 0L, to = 8L) byte strength)
      implements DualsenseTriggerEffect {
      public Weapon {
         Validate.inclusiveBetween(2L, 7L, startPosition, "Start position must be between 2 and 7 inclusive");
         Validate.inclusiveBetween(startPosition + 1, 8L, endPosition, "End position must be between start+1 and 8 inclusive");
         Validate.inclusiveBetween(0L, 8L, strength, "Strength must be between 0 and 8 inclusive");
         Validate.isTrue(startPosition < endPosition, "Start position must be less than end position", new Object[0]);
      }

      @Override
      public DualsenseEffectsState.TriggerEffect createState() {
         if (this.strength > 0) {
            char startAndStopZones = (char)(1 << this.startPosition | 1 << this.endPosition);
            return new DualsenseEffectsState.TriggerEffect(
               (byte)37, new byte[]{(byte)(startAndStopZones & 0xFF), (byte)(startAndStopZones >> '\b' & 0xFF), (byte)(this.strength - 1)}
            );
         } else {
            return DualsenseEffectsState.TriggerEffect.OFF;
         }
      }
   }
}
