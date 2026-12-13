package team.creative.ambientsounds.sound;

import com.google.gson.annotations.SerializedName;
import net.minecraft.util.Mth;
import team.creative.ambientsounds.condition.AmbientCondition;
import team.creative.ambientsounds.engine.AmbientEngine;
import team.creative.ambientsounds.engine.AmbientEngineLoadException;
import team.creative.ambientsounds.environment.AmbientEnvironment;

public class AmbientSoundProperties {
   @SerializedName("transition")
   public Integer transition;
   public Double pitch = 1.0;
   @SerializedName("fade-volume")
   public Double fadeVolume;
   @SerializedName("fade-in-volume")
   public Double fadeInVolume;
   @SerializedName("fade-out-volume")
   public Double fadeOutVolume;
   @SerializedName("fade-pitch")
   public Double fadePitch;
   @SerializedName("fade-in-pitch")
   public Double fadeInPitch;
   @SerializedName("fade-out-pitch")
   public Double fadeOutPitch;
   public Double mute;
   @SerializedName("mute-priority")
   public Double mutePriority;
   @SerializedName("random-offset")
   public boolean randomOffset = true;
   public AmbientCondition.AmbientMinMaxCondition pause;
   public AmbientCondition.AmbientMinMaxCondition length;
   @SerializedName("underwater-pitch")
   public AmbientSoundProperties.AmbientMinMaxClimbingProperty underwaterPitch;
   public String channel;

   public void init(AmbientEngine engine) throws AmbientEngineLoadException {
      if (this.mute != null) {
         this.mute = Mth.clamp(this.mute, 0.0, 1.0);
      }
   }

   public double getFadeInVolume(AmbientEngine engine) {
      if (this.fadeInVolume != null) {
         return this.fadeInVolume;
      } else {
         return this.fadeVolume != null ? this.fadeVolume : engine.fadeVolume;
      }
   }

   public double getFadeOutVolume(AmbientEngine engine) {
      if (this.fadeOutVolume != null) {
         return this.fadeOutVolume;
      } else {
         return this.fadeVolume != null ? this.fadeVolume : engine.fadeVolume;
      }
   }

   public double getFadeInPitch(AmbientEngine engine) {
      if (this.fadeInPitch != null) {
         return this.fadeInPitch;
      } else {
         return this.fadePitch != null ? this.fadePitch : engine.fadePitch;
      }
   }

   public double getFadeOutPitch(AmbientEngine engine) {
      if (this.fadeOutPitch != null) {
         return this.fadeOutPitch;
      } else {
         return this.fadePitch != null ? this.fadePitch : engine.fadePitch;
      }
   }

   public float getPitch(AmbientEnvironment env) {
      if (this.underwaterPitch != null) {
         return (this.pitch != null ? (float)this.pitch.doubleValue() : 1.0F) + (float)this.underwaterPitch.getValue(env.underwater);
      } else {
         return this.pitch != null ? (float)this.pitch.doubleValue() : 1.0F;
      }
   }

   public static class AmbientMinMaxClimbingProperty {
      public double min = 0.0;
      public double max;
      @SerializedName("distance-factor")
      public double distanceFactor = 1.0;

      public double getValue(double value) {
         if (this.max <= this.min) {
            this.max = this.min + 1.0;
         }

         double distance = this.max - this.min;
         return value / distance * this.distanceFactor;
      }
   }
}
