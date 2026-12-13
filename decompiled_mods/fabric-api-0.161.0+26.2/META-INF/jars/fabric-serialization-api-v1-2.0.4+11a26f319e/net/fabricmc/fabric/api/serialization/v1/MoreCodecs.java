package net.fabricmc.fabric.api.serialization.v1;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.impl.serialization.SpecialCodecs;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface MoreCodecs {
   Codec<long[]> LONG_ARRAY = SpecialCodecs.LONG_ARRAY;
   Codec<byte[]> BYTE_ARRAY = SpecialCodecs.BYTE_ARRAY;
}
