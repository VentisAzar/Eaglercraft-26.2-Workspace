package com.noxcrew.noxesium.api.nms.serialization;

import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.Nullable;

public record CommonSerializerPair<T>(Codec<T> codec, @Nullable StreamCodec<? super FriendlyByteBuf, T> streamCodec) {
}
