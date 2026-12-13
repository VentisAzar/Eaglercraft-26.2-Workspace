package dev.isxander.controlify.controller.gyro;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.joml.Vector3fc;

public interface GyroStateC extends Vector3fc {
   GyroStateC ZERO = new GyroState(0.0F, 0.0F, 0.0F);
   Codec<GyroStateC> CODEC_MUTABLE = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.FLOAT.fieldOf("pitch").forGetter(GyroStateC::pitch),
            Codec.FLOAT.fieldOf("yaw").forGetter(GyroStateC::yaw),
            Codec.FLOAT.fieldOf("roll").forGetter(GyroStateC::roll)
         )
         .apply(instance, GyroState::new)
   );

   default float pitch() {
      return this.x();
   }

   default float yaw() {
      return this.y();
   }

   default float roll() {
      return this.z();
   }
}
