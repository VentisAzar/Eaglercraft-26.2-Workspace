package com.geckolib.animation;

import com.geckolib.animation.object.LoopType;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class RawAnimation {
   public static final StreamCodec<ByteBuf, RawAnimation> STREAM_CODEC = StreamCodec.composite(
      RawAnimation.Stage.STREAM_CODEC.apply(ByteBufCodecs.list()), instance -> instance.animationList, RawAnimation::new
   );
   private final List<RawAnimation.Stage> animationList;

   private RawAnimation() {
      this(new ObjectArrayList());
   }

   private RawAnimation(List<RawAnimation.Stage> animationList) {
      this.animationList = animationList;
   }

   public static RawAnimation begin() {
      return new RawAnimation();
   }

   public RawAnimation thenPlay(String animationName) {
      return this.then(animationName, LoopType.DEFAULT);
   }

   public RawAnimation thenLoop(String animationName) {
      return this.then(animationName, LoopType.LOOP);
   }

   public RawAnimation thenWait(int ticks) {
      this.animationList.add(new RawAnimation.Stage("internal.wait", LoopType.PLAY_ONCE, ticks));
      return this;
   }

   public RawAnimation thenPlayAndHold(String animation) {
      return this.then(animation, LoopType.HOLD_ON_LAST_FRAME);
   }

   public RawAnimation thenPlayXTimes(String animationName, int playCount) {
      for (int i = 0; i < playCount; i++) {
         this.then(animationName, i == playCount - 1 ? LoopType.DEFAULT : LoopType.PLAY_ONCE);
      }

      return this;
   }

   public RawAnimation then(String animationName, LoopType loopType) {
      this.animationList.add(new RawAnimation.Stage(animationName, loopType));
      return this;
   }

   public List<RawAnimation.Stage> getAnimationStages() {
      return this.animationList;
   }

   public static RawAnimation copyOf(RawAnimation other) {
      RawAnimation newInstance = begin();
      newInstance.animationList.addAll(other.animationList);
      return newInstance;
   }

   public int getStageCount() {
      return this.animationList.size();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj instanceof RawAnimation otherAnim) {
         return this.animationList.size() != otherAnim.animationList.size() ? false : this.animationList.equals(otherAnim.animationList);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.animationList);
   }

   @Override
   public String toString() {
      return "RawAnimation{" + this.animationList.stream().map(RawAnimation.Stage::toString).collect(Collectors.joining(" -> ")) + "}";
   }

   public record Stage(String animationName, LoopType loopType, int waitTicks) {
      public static final StreamCodec<ByteBuf, RawAnimation.Stage> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8,
         RawAnimation.Stage::animationName,
         ByteBufCodecs.STRING_UTF8.map(LoopType::fromString, LoopType::getId),
         RawAnimation.Stage::loopType,
         ByteBufCodecs.VAR_INT,
         RawAnimation.Stage::waitTicks,
         RawAnimation.Stage::new
      );
      @Internal
      public static final String WAIT = "internal.wait";

      public Stage(String animationName, LoopType loopType) {
         this(animationName, loopType, 0);
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         } else {
            return obj instanceof RawAnimation.Stage(String name, LoopType type, int ticks)
               ? name.equals(this.animationName) && type == this.loopType && ticks == this.waitTicks
               : false;
         }
      }

      @Override
      public String toString() {
         return this.animationName;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.animationName, this.loopType);
      }
   }
}
