package dev.isxander.controlify.controller.dualsense;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.driver.dualsense.DualsenseTriggerEffect;
import dev.isxander.controlify.utils.codec.CExtraCodecs;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.util.ExtraCodecs;

public final class TriggerEffectCodecs {
   public static final MapCodec<DualsenseTriggerEffect.Off> MAP_CODEC_OFF = MapCodec.unit(DualsenseTriggerEffect.Off.INSTANCE);
   public static final MapCodec<DualsenseTriggerEffect.Feedback> MAP_CODEC_FEEDBACK = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            CExtraCodecs.byteRange(0, 9).fieldOf("position").forGetter(DualsenseTriggerEffect.Feedback::position),
            CExtraCodecs.byteRange(0, 8).fieldOf("strength").forGetter(DualsenseTriggerEffect.Feedback::strength)
         )
         .apply(instance, DualsenseTriggerEffect.Feedback::new)
   );
   public static final MapCodec<DualsenseTriggerEffect.Weapon> MAP_CODEC_WEAPON = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            CExtraCodecs.byteRange(2, 7).fieldOf("start_position").forGetter(DualsenseTriggerEffect.Weapon::startPosition),
            CExtraCodecs.byteRange(3, 8).fieldOf("end_position").forGetter(DualsenseTriggerEffect.Weapon::endPosition),
            CExtraCodecs.byteRange(0, 8).fieldOf("strength").forGetter(DualsenseTriggerEffect.Weapon::strength)
         )
         .apply(instance, DualsenseTriggerEffect.Weapon::new)
   );
   public static final MapCodec<DualsenseTriggerEffect.Vibration> MAP_CODEC_VIBRATION = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            CExtraCodecs.byteRange(0, 9).fieldOf("position").forGetter(DualsenseTriggerEffect.Vibration::position),
            CExtraCodecs.byteRange(0, 8).fieldOf("amplitude").forGetter(DualsenseTriggerEffect.Vibration::amplitude),
            Codec.BYTE.fieldOf("frequency").forGetter(DualsenseTriggerEffect.Vibration::frequency)
         )
         .apply(instance, DualsenseTriggerEffect.Vibration::new)
   );
   public static final MapCodec<DualsenseTriggerEffect.FeedbackMultiplePosition> MAP_CODEC_FEEDBACK_MULTIPLE_POSITION = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            CExtraCodecs.byteArray(CExtraCodecs.byteRange(0, 8).listOf(10, 10))
               .fieldOf("strength")
               .forGetter(DualsenseTriggerEffect.FeedbackMultiplePosition::strength)
         )
         .apply(instance, DualsenseTriggerEffect.FeedbackMultiplePosition::new)
   );
   public static final MapCodec<DualsenseTriggerEffect.FeedbackSlope> MAP_CODEC_FEEDBACK_SLOPE = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            CExtraCodecs.byteRange(0, 8).fieldOf("start_position").forGetter(DualsenseTriggerEffect.FeedbackSlope::startPosition),
            CExtraCodecs.byteRange(1, 9).fieldOf("end_position").forGetter(DualsenseTriggerEffect.FeedbackSlope::endPosition),
            CExtraCodecs.byteRange(1, 8).fieldOf("start_strength").forGetter(DualsenseTriggerEffect.FeedbackSlope::startStrength),
            CExtraCodecs.byteRange(1, 8).fieldOf("end_strength").forGetter(DualsenseTriggerEffect.FeedbackSlope::endStrength)
         )
         .apply(instance, DualsenseTriggerEffect.FeedbackSlope::new)
   );
   public static final MapCodec<DualsenseTriggerEffect.VibrationMultiplePosition> MAP_CODEC_VIBRATION_MULTIPLE_POSITION = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.BYTE.fieldOf("frequency").forGetter(DualsenseTriggerEffect.VibrationMultiplePosition::frequency),
            CExtraCodecs.byteArray(CExtraCodecs.byteRange(0, 8).listOf(10, 10))
               .fieldOf("amplitude")
               .forGetter(DualsenseTriggerEffect.VibrationMultiplePosition::amplitude)
         )
         .apply(instance, DualsenseTriggerEffect.VibrationMultiplePosition::new)
   );
   private static final TriggerEffectCodecs.TriggerEffectType<DualsenseTriggerEffect.Off> TYPE_OFF = new TriggerEffectCodecs.TriggerEffectType<>(
      "off", MAP_CODEC_OFF
   );
   private static final TriggerEffectCodecs.TriggerEffectType<DualsenseTriggerEffect.Feedback> TYPE_FEEDBACK = new TriggerEffectCodecs.TriggerEffectType<>(
      "feedback", MAP_CODEC_FEEDBACK
   );
   private static final TriggerEffectCodecs.TriggerEffectType<DualsenseTriggerEffect.Weapon> TYPE_WEAPON = new TriggerEffectCodecs.TriggerEffectType<>(
      "weapon", MAP_CODEC_WEAPON
   );
   private static final TriggerEffectCodecs.TriggerEffectType<DualsenseTriggerEffect.Vibration> TYPE_VIBRATION = new TriggerEffectCodecs.TriggerEffectType<>(
      "vibration", MAP_CODEC_VIBRATION
   );
   private static final TriggerEffectCodecs.TriggerEffectType<DualsenseTriggerEffect.FeedbackMultiplePosition> TYPE_FEEDBACK_MULTIPLE_POSITION = new TriggerEffectCodecs.TriggerEffectType<>(
      "feedback_multiple_position", MAP_CODEC_FEEDBACK_MULTIPLE_POSITION
   );
   private static final TriggerEffectCodecs.TriggerEffectType<DualsenseTriggerEffect.FeedbackSlope> TYPE_FEEDBACK_SLOPE = new TriggerEffectCodecs.TriggerEffectType<>(
      "feedback_slope", MAP_CODEC_FEEDBACK_SLOPE
   );
   private static final TriggerEffectCodecs.TriggerEffectType<DualsenseTriggerEffect.VibrationMultiplePosition> TYPE_VIBRATION_MULTIPLE_POSITION = new TriggerEffectCodecs.TriggerEffectType<>(
      "vibration_multiple_position", MAP_CODEC_VIBRATION_MULTIPLE_POSITION
   );
   private static final Map<String, TriggerEffectCodecs.TriggerEffectType<? extends DualsenseTriggerEffect>> TYPES_BY_ID = Stream.of(
         TYPE_OFF, TYPE_FEEDBACK, TYPE_WEAPON, TYPE_VIBRATION, TYPE_FEEDBACK_MULTIPLE_POSITION, TYPE_FEEDBACK_SLOPE, TYPE_VIBRATION_MULTIPLE_POSITION
      )
      .collect(Collectors.toUnmodifiableMap(TriggerEffectCodecs.TriggerEffectType::id, Function.identity()));
   private static final Codec<TriggerEffectCodecs.TriggerEffectType<? extends DualsenseTriggerEffect>> TYPE_CODEC = ExtraCodecs.idResolverCodec(
      Codec.STRING, TYPES_BY_ID::get, TriggerEffectCodecs.TriggerEffectType::id
   );
   public static final Codec<DualsenseTriggerEffect> CODEC = TYPE_CODEC.dispatch("type", effect -> {
      return switch (effect) {
         case DualsenseTriggerEffect.Off var3 -> TYPE_OFF;
         case DualsenseTriggerEffect.Feedback var4 -> TYPE_FEEDBACK;
         case DualsenseTriggerEffect.Weapon var5 -> TYPE_WEAPON;
         case DualsenseTriggerEffect.Vibration var6 -> TYPE_VIBRATION;
         case DualsenseTriggerEffect.FeedbackMultiplePosition var7 -> TYPE_FEEDBACK_MULTIPLE_POSITION;
         case DualsenseTriggerEffect.FeedbackSlope var8 -> TYPE_FEEDBACK_SLOPE;
         case DualsenseTriggerEffect.VibrationMultiplePosition var9 -> TYPE_VIBRATION_MULTIPLE_POSITION;
         default -> throw new MatchException(null, null);
      };
   }, TriggerEffectCodecs.TriggerEffectType::mapCodec);

   private TriggerEffectCodecs() {
   }

   private record TriggerEffectType<T extends DualsenseTriggerEffect>(String id, MapCodec<T> mapCodec) {
   }
}
