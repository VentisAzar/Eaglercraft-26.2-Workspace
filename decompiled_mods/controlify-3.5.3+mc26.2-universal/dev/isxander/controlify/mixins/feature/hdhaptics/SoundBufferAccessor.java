package dev.isxander.controlify.mixins.feature.hdhaptics;

import com.mojang.blaze3d.audio.SoundBuffer;
import java.nio.ByteBuffer;
import javax.sound.sampled.AudioFormat;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SoundBuffer.class)
public interface SoundBufferAccessor {
   @Accessor("data")
   @Nullable
   ByteBuffer controlify$getData();

   @Accessor("format")
   AudioFormat controlify$getFormat();
}
