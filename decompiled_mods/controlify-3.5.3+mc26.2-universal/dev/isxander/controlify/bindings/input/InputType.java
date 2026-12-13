package dev.isxander.controlify.bindings.input;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapEncoder;
import dev.isxander.controlify.utils.CUtil;
import dev.isxander.controlify.utils.codec.CExtraCodecs;
import dev.isxander.controlify.utils.codec.StrictEitherMapCodec;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;

public record InputType<T extends Input>(String id, MapCodec<T> codec) implements StringRepresentable {
   public static final InputType<ButtonInput> BUTTON = new InputType<>("button", ButtonInput.CODEC);
   public static final InputType<AxisInput> AXIS = new InputType<>("axis", AxisInput.CODEC);
   public static final InputType<HatInput> HAT = new InputType<>("hat", HatInput.CODEC);
   public static final InputType<EmptyInput> EMPTY = new InputType<>("empty", EmptyInput.CODEC);
   public static final InputType<?>[] TYPES = new InputType[]{BUTTON, AXIS, HAT, EMPTY};

   public static <T extends StringRepresentable, E> MapCodec<E> createCodec(
      T[] types, Function<T, MapCodec<? extends E>> codecGetter, Function<E, T> typeGetter, String typeFieldName
   ) {
      MapCodec<E> fuzzyCodec = CExtraCodecs.fuzzyMap(
         Stream.<T>of(types).map(codecGetter).toList(), obj -> (MapEncoder<? extends E>)codecGetter.apply(typeGetter.apply(obj))
      );
      Codec<T> typeCodec = ExtraCodecs.orCompressed(
         CExtraCodecs.stringResolver(StringRepresentable::getSerializedName, CUtil.createNameLookup(types, Function.identity())),
         ExtraCodecs.idResolverCodec(Util.createIndexLookup(Arrays.asList(types)), i -> i >= 0 && i < types.length ? types[i] : null, -1)
      );
      MapCodec<E> typedCodec = typeCodec.dispatchMap(typeFieldName, typeGetter, codecGetter);
      MapCodec<E> eitherCodec = new StrictEitherMapCodec(typeFieldName, typedCodec, fuzzyCodec, false);
      return CExtraCodecs.orCompressed(eitherCodec, typedCodec);
   }

   @NotNull
   public String getSerializedName() {
      return (R)this.id();
   }
}
