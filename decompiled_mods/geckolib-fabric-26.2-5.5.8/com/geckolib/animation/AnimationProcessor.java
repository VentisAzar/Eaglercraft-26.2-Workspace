package com.geckolib.animation;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.object.EasingType;
import com.geckolib.animation.state.AnimationPoint;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.animation.state.ControllerState;
import com.geckolib.animation.state.EasingState;
import com.geckolib.cache.animation.Animation;
import com.geckolib.cache.animation.BoneAnimation;
import com.geckolib.cache.animation.Keyframe;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.MolangQueries;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.util.ClientUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

@Internal
public class AnimationProcessor {
   public static <T extends GeoAnimatable> void extractControllerStates(T animatable, GeoRenderState renderState, GeoModel<T> geoModel) {
      AnimatableManager<T> manager = Objects.requireNonNull(renderState.getGeckolibData((DataTicket<AnimatableManager<T>>)DataTickets.ANIMATABLE_MANAGER));
      Collection<AnimationController<T>> controllers = manager.getAnimationControllers().values();
      double tick = renderState.getAnimatableAge();
      List<ControllerState> controllerStates = new ObjectArrayList(controllers.size());
      manager.markRenderedAt(tick);
      if (!controllers.isEmpty()) {
         float partialTick = renderState.getPartialTick();
         Level level = ClientUtil.getLevel();
         Player player = ClientUtil.getClientPlayer();
         Vec3 cameraPos = ClientUtil.getCameraPos();
         double renderTime = tick - manager.getFirstRenderTick();
         if (level != null && player != null) {
            for (AnimationController<T> controller : controllers) {
               MolangQueries.Actor<T> actor = new MolangQueries.Actor<>(animatable, renderState, controller, renderTime, partialTick, level, player, cameraPos);
               ControllerState controllerState = controller.extractControllerState(animatable, renderState, manager, actor, geoModel);
               if (controllerState != null) {
                  controllerStates.add(controllerState);
               }
            }
         }
      }

      renderState.addGeckolibData(DataTickets.ANIMATION_CONTROLLER_STATES, controllerStates.toArray(new ControllerState[0]));
   }

   public static void createBoneSnapshots(ControllerState controllerState, BoneSnapshots snapshots) {
      AnimationPoint animation = controllerState.animationPoint();
      AnimationPoint prevAnimation = controllerState.prevAnimationPoint();
      EasingType easingOverride = controllerState.easingOverride();
      boolean additive = controllerState.additive();
      BoneAnimation[] boneAnimations = animation.animation().boneAnimations();
      Set<String> transitionedBones = controllerState.transitionTime() >= 0.0 ? new ObjectOpenHashSet(boneAnimations.length) : null;

      for (int boneIndex = 0; boneIndex < boneAnimations.length; boneIndex++) {
         String boneName = boneAnimations[boneIndex].boneName();
         BoneSnapshot snapshot = snapshots.get(boneName).orElse(null);
         if (snapshot != null) {
            if (transitionedBones != null) {
               transitionedBones.add(boneName);
            }

            setSnapshotScale(snapshot, boneIndex, controllerState, additive, animation, prevAnimation, easingOverride);
            setSnapshotRotation(snapshot, boneIndex, controllerState, additive, animation, prevAnimation, easingOverride);
            setSnapshotTranslation(snapshot, boneIndex, controllerState, additive, animation, prevAnimation, easingOverride);
         }
      }

      if (prevAnimation != null && transitionedBones != null) {
         ControllerState resetState = createTransitionControllerState(prevAnimation, controllerState, controllerState.transitionTime());
         BoneAnimation[] transitionBoneAnimations = prevAnimation.animation().boneAnimations();

         for (int boneIndex = 0; boneIndex < transitionBoneAnimations.length; boneIndex++) {
            String boneName = transitionBoneAnimations[boneIndex].boneName();
            if (!transitionedBones.contains(boneName)) {
               BoneSnapshot snapshot = snapshots.get(boneName).orElse(null);
               if (snapshot != null) {
                  setSnapshotScale(snapshot, boneIndex, resetState, additive, prevAnimation, null, easingOverride);
                  setSnapshotRotation(snapshot, boneIndex, resetState, additive, prevAnimation, null, easingOverride);
                  setSnapshotTranslation(snapshot, boneIndex, resetState, additive, prevAnimation, null, easingOverride);
               }
            }
         }
      }
   }

   private static void setSnapshotScale(
      BoneSnapshot snapshot,
      int boneIndex,
      ControllerState controllerState,
      boolean additive,
      AnimationPoint animation,
      @Nullable AnimationPoint prevAnimation,
      @Nullable EasingType easingOverride
   ) {
      float xScale = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.SCALE, AnimationPoint.Axis.X, easingOverride
      );
      float yScale = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.SCALE, AnimationPoint.Axis.Y, easingOverride
      );
      float zScale = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.SCALE, AnimationPoint.Axis.Z, easingOverride
      );
      if (additive) {
         xScale *= snapshot.getScaleX();
         yScale *= snapshot.getScaleY();
         zScale *= snapshot.getScaleZ();
      }

      snapshot.setScale(xScale, yScale, zScale);
   }

   private static void setSnapshotRotation(
      BoneSnapshot snapshot,
      int boneIndex,
      ControllerState controllerState,
      boolean additive,
      AnimationPoint animation,
      @Nullable AnimationPoint prevAnimation,
      @Nullable EasingType easingOverride
   ) {
      float xRot = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.ROTATION, AnimationPoint.Axis.X, easingOverride
      );
      float yRot = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.ROTATION, AnimationPoint.Axis.Y, easingOverride
      );
      float zRot = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.ROTATION, AnimationPoint.Axis.Z, easingOverride
      );
      if (additive) {
         xRot += snapshot.getRotX();
         yRot += snapshot.getRotY();
         zRot += snapshot.getRotZ();
      }

      snapshot.setRotation(xRot, yRot, zRot);
   }

   private static void setSnapshotTranslation(
      BoneSnapshot snapshot,
      int boneIndex,
      ControllerState controllerState,
      boolean additive,
      AnimationPoint animation,
      @Nullable AnimationPoint prevAnimation,
      @Nullable EasingType easingOverride
   ) {
      float xPos = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.TRANSLATION, AnimationPoint.Axis.X, easingOverride
      );
      float yPos = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.TRANSLATION, AnimationPoint.Axis.Y, easingOverride
      );
      float zPos = findAnimationPointValue(
         snapshot, controllerState, animation, prevAnimation, boneIndex, AnimationPoint.Transform.TRANSLATION, AnimationPoint.Axis.Z, easingOverride
      );
      if (additive) {
         xPos += snapshot.getTranslateX();
         yPos += snapshot.getTranslateY();
         zPos += snapshot.getTranslateZ();
      }

      snapshot.setTranslation(xPos, yPos, zPos);
   }

   public static float findAnimationPointValue(
      BoneSnapshot boneSnapshot,
      ControllerState controllerState,
      AnimationPoint animation,
      @Nullable AnimationPoint prevAnimation,
      int boneIndex,
      AnimationPoint.Transform transform,
      AnimationPoint.Axis axis,
      @Nullable EasingType easingOverride
   ) {
      if (controllerState.transitionTime() >= 0.0) {
         return prevAnimation != null
            ? findTransitionPointValue(boneSnapshot, controllerState, animation, prevAnimation, boneIndex, transform, axis, easingOverride)
            : findResetPointValue(boneSnapshot, controllerState, animation, boneIndex, transform, axis, easingOverride);
      } else {
         Keyframe fromKeyframe = animation.getCurrentKeyframe(boneIndex, transform, axis);
         Keyframe toKeyframe;
         if (fromKeyframe != null && (toKeyframe = animation.getNextKeyframe(boneIndex, transform, axis)) != null) {
            double from = fromKeyframe.endValue().get(controllerState);
            double to = toKeyframe.endValue().get(controllerState);
            double delta = toKeyframe.length() == 0.0 ? 0.0 : (animation.animTime() - fromKeyframe.startTime()) / toKeyframe.length();
            EasingType easingType = easingOverride != null ? easingOverride : toKeyframe.easingType();
            return easingType == EasingType.LINEAR
               ? (float)Mth.lerp(delta, from, to)
               : (float)new EasingState(easingType, toKeyframe.easingArgs(), delta, from, to).interpolate(controllerState);
         } else {
            return transform.defaultValue;
         }
      }
   }

   private static float findTransitionPointValue(
      BoneSnapshot boneSnapshot,
      ControllerState controllerState,
      AnimationPoint animation,
      AnimationPoint prevAnimation,
      int boneIndex,
      AnimationPoint.Transform transform,
      AnimationPoint.Axis axis,
      @Nullable EasingType easingOverride
   ) {
      Keyframe toKeyframe = animation.getCurrentKeyframe(boneIndex, transform, axis);
      if (toKeyframe == null) {
         return transform.defaultValue;
      }

      int prevBoneIndex = prevAnimation.findBoneIndex(boneSnapshot.getBone());
      double from = prevBoneIndex < 0
         ? transform.defaultValue
         : wrapRotation(
            findAnimationPointValue(
               boneSnapshot,
               createTransitionControllerState(prevAnimation, controllerState, -1.0),
               prevAnimation,
               null,
               prevBoneIndex,
               transform,
               axis,
               prevAnimation.easingOverride()
            ),
            transform
         );
      double to = toKeyframe.startValue().get(controllerState);
      double delta = controllerState.transitionTicks() == 0
         ? 1.0
         : Math.min(1.0, controllerState.transitionTime() / (controllerState.transitionTicks() / 20.0));
      EasingType easingType = easingOverride != null ? easingOverride : toKeyframe.easingType();
      return easingType == EasingType.LINEAR
         ? (float)Mth.lerp(delta, from, to)
         : (float)new EasingState(easingType, toKeyframe.easingArgs(), delta, from, to).interpolate(controllerState);
   }

   private static ControllerState createTransitionControllerState(AnimationPoint prevAnimation, ControllerState controllerState, double transitionTime) {
      return new ControllerState(
         prevAnimation,
         null,
         transitionTime,
         controllerState.transitionTicks(),
         controllerState.additive(),
         controllerState.easingOverride(),
         controllerState.renderState(),
         controllerState.queryValues()
      );
   }

   private static float findResetPointValue(
      BoneSnapshot boneSnapshot,
      ControllerState controllerState,
      AnimationPoint animation,
      int boneIndex,
      AnimationPoint.Transform transform,
      AnimationPoint.Axis axis,
      @Nullable EasingType easingOverride
   ) {
      ControllerState previousState = new ControllerState(
         controllerState.animationPoint(),
         null,
         -1.0,
         0,
         controllerState.additive(),
         controllerState.easingOverride(),
         controllerState.renderState(),
         controllerState.queryValues()
      );
      double delta = Math.min(1.0, controllerState.transitionTime() / (controllerState.transitionTicks() / 20.0));
      double from = wrapRotation(findAnimationPointValue(boneSnapshot, previousState, animation, null, boneIndex, transform, axis, easingOverride), transform);
      double to = transform.defaultValue;
      EasingType easingType = easingOverride == null ? EasingType.LINEAR : easingOverride;
      return easingType == EasingType.LINEAR
         ? (float)Mth.lerp(delta, from, to)
         : (float)new EasingState(easingType, new MathValue[0], delta, from, to).interpolate(controllerState);
   }

   private static double wrapRotation(double value, AnimationPoint.Transform transform) {
      return transform != AnimationPoint.Transform.ROTATION ? value : Mth.wrapDegrees(value * 180.0F / (float)Math.PI) * (float) (Math.PI / 180.0);
   }

   public static <T extends GeoAnimatable> @Nullable Animation getOrCreateAnimation(RawAnimation.Stage stage, T animatable, GeoModel<T> geoModel) {
      return stage.animationName() == "internal.wait"
         ? Animation.generateWaitAnimation(stage.waitTicks() / 20.0)
         : geoModel.getBakedAnimation(animatable, stage.animationName());
   }
}
