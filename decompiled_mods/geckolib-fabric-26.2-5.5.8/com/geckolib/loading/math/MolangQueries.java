package com.geckolib.loading.math;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.state.ControllerState;
import com.geckolib.constant.DataTickets;
import com.geckolib.loading.math.value.Variable;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.util.ClientUtil;
import it.unimi.dsi.fastutil.objects.Reference2DoubleMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentUser;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;

public final class MolangQueries {
   public static final String ACTOR_COUNT = "query.actor_count";
   public static final String ANIM_TIME = "query.anim_time";
   public static final String BLOCK_STATE = "query.block_state";
   public static final String BLOCKING = "query.blocking";
   public static final String BODY_X_ROTATION = "query.body_x_rotation";
   public static final String BODY_Y_ROTATION = "query.body_y_rotation";
   public static final String CAN_CLIMB = "query.can_climb";
   public static final String CAN_FLY = "query.can_fly";
   public static final String CAN_SWIM = "query.can_swim";
   public static final String CAN_WALK = "query.can_walk";
   public static final String CARDINAL_FACING = "query.cardinal_facing";
   public static final String CARDINAL_FACING_2D = "query.cardinal_facing_2d";
   public static final String CARDINAL_PLAYER_FACING = "query.cardinal_player_facing";
   public static final String CONTROLLER_SPEED = "query.controller_speed";
   public static final String DAY = "query.day";
   public static final String DEATH_TICKS = "query.death_ticks";
   public static final String DISTANCE_FROM_CAMERA = "query.distance_from_camera";
   public static final String EQUIPMENT_COUNT = "query.equipment_count";
   public static final String FRAME_ALPHA = "query.frame_alpha";
   public static final String GET_ACTOR_INFO_ID = "query.get_actor_info_id";
   public static final String GROUND_SPEED = "query.ground_speed";
   public static final String HAS_CAPE = "query.has_cape";
   public static final String HAS_COLLISION = "query.has_collision";
   public static final String HAS_GRAVITY = "query.has_gravity";
   public static final String HAS_HEAD_GEAR = "query.has_head_gear";
   public static final String HAS_OWNER = "query.has_owner";
   public static final String HAS_PLAYER_RIDER = "query.has_player_rider";
   public static final String HAS_RIDER = "query.has_rider";
   public static final String HEAD_X_ROTATION = "query.head_x_rotation";
   public static final String HEAD_Y_ROTATION = "query.head_y_rotation";
   public static final String HEALTH = "query.health";
   public static final String HURT_TIME = "query.hurt_time";
   public static final String INVULNERABLE_TICKS = "query.invulnerable_ticks";
   public static final String IS_ALIVE = "query.is_alive";
   public static final String IS_ANGRY = "query.is_angry";
   public static final String IS_BABY = "query.is_baby";
   public static final String IS_BREATHING = "query.is_breathing";
   public static final String IS_ENCHANTED = "query.is_enchanted";
   public static final String IS_FIRE_IMMUNE = "query.is_fire_immune";
   public static final String IS_FIRST_PERSON = "query.is_first_person";
   public static final String IS_IN_CONTACT_WITH_WATER = "query.is_in_contact_with_water";
   public static final String IS_IN_LAVA = "query.is_in_lava";
   public static final String IS_IN_WATER = "query.is_in_water";
   public static final String IS_IN_WATER_OR_RAIN = "query.is_in_water_or_rain";
   public static final String IS_INVISIBLE = "query.is_invisible";
   public static final String IS_LEASHED = "query.is_leashed";
   public static final String IS_MOVING = "query.is_moving";
   public static final String IS_ON_FIRE = "query.is_on_fire";
   public static final String IS_ON_GROUND = "query.is_on_ground";
   public static final String IS_RIDING = "query.is_riding";
   public static final String IS_SADDLED = "query.is_saddled";
   public static final String IS_SILENT = "query.is_silent";
   public static final String IS_SLEEPING = "query.is_sleeping";
   public static final String IS_SNEAKING = "query.is_sneaking";
   public static final String IS_SPRINTING = "query.is_sprinting";
   public static final String IS_STACKABLE = "query.is_stackable";
   public static final String IS_SWIMMING = "query.is_swimming";
   public static final String IS_USING_ITEM = "query.is_using_item";
   public static final String IS_WALL_CLIMBING = "query.is_wall_climbing";
   public static final String ITEM_MAX_USE_DURATION = "query.item_max_use_duration";
   public static final String LIFE_TIME = "query.life_time";
   public static final String LIMB_SWING = "query.limb_swing";
   public static final String LIMB_SWING_AMOUNT = "query.limb_swing_amount";
   public static final String MAIN_HAND_ITEM_MAX_DURATION = "query.main_hand_item_max_duration";
   public static final String MAIN_HAND_ITEM_USE_DURATION = "query.main_hand_item_use_duration";
   public static final String MAX_DURABILITY = "query.max_durability";
   public static final String MAX_HEALTH = "query.max_health";
   public static final String MOON_BRIGHTNESS = "query.moon_brightness";
   public static final String MOON_PHASE = "query.moon_phase";
   public static final String MOVEMENT_DIRECTION = "query.movement_direction";
   public static final String PLAYER_LEVEL = "query.player_level";
   public static final String REMAINING_DURABILITY = "query.remaining_durability";
   public static final String RIDER_BODY_X_ROTATION = "query.rider_body_x_rotation";
   public static final String RIDER_BODY_Y_ROTATION = "query.rider_body_y_rotation";
   public static final String RIDER_HEAD_X_ROTATION = "query.rider_head_x_rotation";
   public static final String RIDER_HEAD_Y_ROTATION = "query.rider_head_y_rotation";
   public static final String SCALE = "query.scale";
   public static final String SLEEP_ROTATION = "query.sleep_rotation";
   public static final String TIME_OF_DAY = "query.time_of_day";
   public static final String TIME_STAMP = "query.time_stamp";
   public static final String VERTICAL_SPEED = "query.vertical_speed";
   public static final String YAW_SPEED = "query.yaw_speed";
   private static final Map<String, Variable> VARIABLES = new ConcurrentHashMap<>();
   private static final Map<Variable, ToDoubleFunction<MolangQueries.Actor<? extends GeoAnimatable>>> ACTOR_VARIABLES = Reference2ObjectMaps.synchronize(
      new Reference2ObjectOpenHashMap()
   );

   public static boolean isExistingVariable(String name) {
      return VARIABLES.containsKey(expandShorthandPrefix(name.toLowerCase(Locale.ROOT)));
   }

   static void registerVariable(Variable variable) {
      VARIABLES.put(expandShorthandPrefix(variable.name().toLowerCase(Locale.ROOT)), variable);
   }

   static Variable getVariableFor(String name) {
      return VARIABLES.computeIfAbsent(expandShorthandPrefix(name.toLowerCase(Locale.ROOT)), key -> new Variable(key, 0.0));
   }

   private static String expandShorthandPrefix(String name) {
      if (name.length() >= 2 && name.charAt(1) == '.') {
         return switch (name.charAt(0)) {
            case 'c' -> "context." + name.substring(2);
            case 'q' -> "query." + name.substring(2);
            case 't' -> "temp." + name.substring(2);
            case 'v' -> "variable." + name.substring(2);
            default -> name;
         };
      } else {
         return name;
      }
   }

   public static <T> void setActorVariable(String name, ToDoubleFunction<MolangQueries.Actor<T>> valueFunction) {
      Variable variable = getVariableFor(name.toLowerCase(Locale.ROOT));
      ACTOR_VARIABLES.put(variable, valueFunction);
      variable.set(state -> state.getQueryValue(variable));
   }

   public static <T extends GeoAnimatable> void setVariableFunction(String name, ToDoubleFunction<ControllerState> valueFunction) {
      Variable variable = getVariableFor(name.toLowerCase(Locale.ROOT));
      if (ACTOR_VARIABLES.containsKey(variable)) {
         throw new IllegalArgumentException("Cannot replace actor variables");
      }

      variable.set(valueFunction);
   }

   public static void setVariableValue(String name, double value) {
      Variable variable = getVariableFor(name.toLowerCase(Locale.ROOT));
      if (ACTOR_VARIABLES.containsKey(variable)) {
         throw new IllegalArgumentException("Cannot replace actor variables");
      }

      variable.set(value);
   }

   public static <T extends GeoAnimatable> void buildActorVariables(
      MolangQueries.Actor<T> actor, Set<Variable> variables, Reference2DoubleMap<Variable> valueMap
   ) {
      for (Variable variable : variables) {
         ToDoubleFunction<MolangQueries.Actor<? extends GeoAnimatable>> function = ACTOR_VARIABLES.get(variable);
         if (function != null && !valueMap.containsKey(variable)) {
            valueMap.put(variable, function.applyAsDouble(actor));
         }
      }
   }

   private static void setDefaultQueryValues() {
      setVariableValue("PI", Math.PI);
      setVariableValue("E", Math.E);
      setActorVariable("query.actor_count", actor -> ClientUtil.getVisibleEntityCount());
      setVariableFunction("query.anim_time", state -> state.animationPoint().animTime());
      setActorVariable("query.controller_speed", actor -> actor.controller.getAnimationSpeed());
      setActorVariable("query.cardinal_player_facing", actor -> actor.clientPlayer.getDirection().ordinal());
      setActorVariable("query.day", actor -> actor.level.getGameTime() / 24000.0);
      setActorVariable("query.frame_alpha", actor -> actor.partialTick);
      setActorVariable("query.has_cape", actor -> ClientUtil.clientPlayerHasCape() ? 1.0 : 0.0);
      setActorVariable("query.is_first_person", actor -> ClientUtil.isFirstPerson() ? 1.0 : 0.0);
      setActorVariable("query.life_time", actor -> actor.renderTime / 20.0);
      setActorVariable("query.moon_brightness", actor -> DimensionType.MOON_BRIGHTNESS_PER_PHASE[ClientUtil.getClientMoonPhase().index()]);
      setActorVariable("query.moon_phase", actor -> ClientUtil.getClientMoonPhase().index());
      setActorVariable("query.player_level", actor -> actor.clientPlayer.experienceLevel);
      setActorVariable("query.time_of_day", actor -> actor.level.getDefaultClockTime() % 24000L / 24000.0);
      setActorVariable("query.time_stamp", actor -> actor.level.getGameTime());
      setDefaultBlockEntityQueryValues();
      setDefaultEntityQueryValues();
      setDefaultLivingEntityQueryValues();
      setDefaultMobQueryValues();
      setDefaultItemQueryValues();
   }

   private static void setDefaultBlockEntityQueryValues() {
      setActorVariable(
         "query.block_state",
         actor -> ((BlockEntity)actor.animatable)
            .getBlockState()
            .getBlock()
            .getStateDefinition()
            .getPossibleStates()
            .indexOf(((BlockEntity)actor.animatable).getBlockState())
      );
   }

   private static void setDefaultEntityQueryValues() {
      setActorVariable(
         "query.body_x_rotation", actor -> actor.animatable instanceof LivingEntity ? 0.0 : ((Entity)actor.animatable).getViewXRot(actor.partialTick)
      );
      setActorVariable(
         "query.body_y_rotation",
         actor -> actor.animatable instanceof LivingEntity living
            ? Mth.lerp(actor.partialTick, living.yBodyRotO, living.yBodyRot)
            : ((Entity)actor.animatable).getViewYRot(actor.partialTick)
      );
      setActorVariable("query.cardinal_facing", actor -> ((Entity)actor.animatable).getDirection().get3DDataValue());
      setActorVariable("query.cardinal_facing_2d", actor -> {
         int directionId = ((Entity)actor.animatable).getDirection().get3DDataValue();
         return directionId < 2 ? 6.0 : directionId;
      });
      setActorVariable("query.distance_from_camera", actor -> actor.cameraPos.distanceTo(((Entity)actor.animatable).position()));
      setActorVariable("query.get_actor_info_id", actor -> ((Entity)actor.animatable).getId());
      setActorVariable(
         "query.equipment_count",
         actor -> actor.animatable instanceof EquipmentUser equipmentUser
            ? Arrays.stream(EquipmentSlot.values()).filter(EquipmentSlot::isArmor).filter(slot -> !equipmentUser.getItemBySlot(slot).isEmpty()).count()
            : 0L
      );
      setActorVariable("query.has_collision", actor -> !((Entity)actor.animatable).noPhysics ? 1.0 : 0.0);
      setActorVariable("query.has_gravity", actor -> !((Entity)actor.animatable).isNoGravity() ? 1.0 : 0.0);
      setActorVariable("query.has_owner", actor -> actor.animatable instanceof OwnableEntity ownable && ownable.getOwnerReference() != null ? 1 : 0);
      setActorVariable("query.has_player_rider", actor -> ((Entity)actor.animatable).hasPassenger(Player.class::isInstance) ? 1.0 : 0.0);
      setActorVariable("query.has_rider", actor -> ((Entity)actor.animatable).isVehicle() ? 1.0 : 0.0);
      setActorVariable("query.is_alive", actor -> ((Entity)actor.animatable).isAlive() ? 1.0 : 0.0);
      setActorVariable("query.is_angry", actor -> actor.animatable instanceof NeutralMob neutralMob && neutralMob.isAngry() ? 1 : 0);
      setActorVariable("query.is_breathing", actor -> ((Entity)actor.animatable).getAirSupply() >= ((Entity)actor.animatable).getMaxAirSupply() ? 1.0 : 0.0);
      setActorVariable("query.is_fire_immune", actor -> ((Entity)actor.animatable).getType().fireImmune() ? 1.0 : 0.0);
      setActorVariable("query.is_invisible", actor -> ((Entity)actor.animatable).isInvisible() ? 1.0 : 0.0);
      setActorVariable("query.is_in_contact_with_water", actor -> ((Entity)actor.animatable).isInWaterOrRain() ? 1.0 : 0.0);
      setActorVariable("query.is_in_lava", actor -> ((Entity)actor.animatable).isInLava() ? 1.0 : 0.0);
      setActorVariable("query.is_in_water", actor -> ((Entity)actor.animatable).isInWater() ? 1.0 : 0.0);
      setActorVariable("query.is_in_water_or_rain", actor -> ((Entity)actor.animatable).isInWaterOrRain() ? 1.0 : 0.0);
      setActorVariable("query.is_leashed", actor -> actor.animatable instanceof Leashable leashable && leashable.isLeashed() ? 1 : 0);
      setActorVariable("query.is_moving", actor -> actor.renderState.getOrDefaultGeckolibData(DataTickets.IS_MOVING, false) ? 1.0 : 0.0);
      setActorVariable("query.is_on_fire", actor -> ((Entity)actor.animatable).isOnFire() ? 1.0 : 0.0);
      setActorVariable("query.is_on_ground", actor -> ((Entity)actor.animatable).onGround() ? 1.0 : 0.0);
      setActorVariable("query.is_riding", actor -> ((Entity)actor.animatable).isPassenger() ? 1.0 : 0.0);
      setActorVariable(
         "query.is_saddled",
         actor -> actor.animatable instanceof EquipmentUser equipmentUser && !equipmentUser.getItemBySlot(EquipmentSlot.SADDLE).isEmpty() ? 1 : 0
      );
      setActorVariable("query.is_silent", actor -> ((Entity)actor.animatable).isSilent() ? 1.0 : 0.0);
      setActorVariable("query.is_sneaking", actor -> ((Entity)actor.animatable).isCrouching() ? 1.0 : 0.0);
      setActorVariable("query.is_sprinting", actor -> ((Entity)actor.animatable).isSprinting() ? 1.0 : 0.0);
      setActorVariable("query.is_swimming", actor -> ((Entity)actor.animatable).isSwimming() ? 1.0 : 0.0);
      setActorVariable(
         "query.movement_direction",
         actor -> actor.renderState.getOrDefaultGeckolibData(DataTickets.IS_MOVING, false)
            ? Direction.getApproximateNearest(((Entity)actor.animatable).getDeltaMovement()).get3DDataValue()
            : 6.0
      );
      setActorVariable(
         "query.rider_body_x_rotation",
         actor -> ((Entity)actor.animatable).isVehicle()
            ? (
               ((Entity)actor.animatable).getFirstPassenger() instanceof LivingEntity
                  ? 0.0
                  : ((Entity)actor.animatable).getFirstPassenger().getViewXRot(actor.partialTick)
            )
            : 0.0
      );
      setActorVariable(
         "query.rider_body_y_rotation",
         actor -> ((Entity)actor.animatable).isVehicle()
            ? (
               ((Entity)actor.animatable).getFirstPassenger() instanceof LivingEntity living
                  ? Mth.lerp(actor.partialTick, living.yBodyRotO, living.yBodyRot)
                  : ((Entity)actor.animatable).getFirstPassenger().getViewYRot(actor.partialTick)
            )
            : 0.0
      );
      setActorVariable(
         "query.rider_head_x_rotation",
         actor -> ((Entity)actor.animatable).getFirstPassenger() instanceof LivingEntity living ? living.getViewXRot(actor.partialTick) : 0.0
      );
      setActorVariable(
         "query.rider_head_y_rotation",
         actor -> ((Entity)actor.animatable).getFirstPassenger() instanceof LivingEntity living ? living.getViewYRot(actor.partialTick) : 0.0
      );
      setActorVariable("query.vertical_speed", actor -> ((Entity)actor.animatable).getDeltaMovement().y);
      setActorVariable("query.yaw_speed", actor -> ((Entity)actor.animatable).getYRot() - ((Entity)actor.animatable).yRotO);
   }

   private static void setDefaultLivingEntityQueryValues() {
      setActorVariable("query.blocking", actor -> ((LivingEntity)actor.animatable).isBlocking() ? 1.0 : 0.0);
      setActorVariable(
         "query.death_ticks", actor -> ((LivingEntity)actor.animatable).deathTime == 0 ? 0.0 : ((LivingEntity)actor.animatable).deathTime + actor.partialTick
      );
      setActorVariable("query.ground_speed", actor -> ((LivingEntity)actor.animatable).getDeltaMovement().horizontalDistance());
      setActorVariable("query.has_head_gear", actor -> !((LivingEntity)actor.animatable).getItemBySlot(EquipmentSlot.HEAD).isEmpty() ? 1.0 : 0.0);
      setActorVariable(
         "query.head_x_rotation",
         actor -> actor.renderState
            .getOrDefaultGeckolibData(DataTickets.ENTITY_PITCH, ((LivingEntity)actor.animatable).getViewXRot(actor.partialTick))
            .floatValue()
      );
      setActorVariable(
         "query.head_y_rotation",
         actor -> actor.renderState
            .getOrDefaultGeckolibData(DataTickets.ENTITY_YAW, ((LivingEntity)actor.animatable).getViewYRot(actor.partialTick))
            .floatValue()
      );
      setActorVariable("query.health", actor -> ((LivingEntity)actor.animatable).getHealth());
      setActorVariable(
         "query.hurt_time", actor -> ((LivingEntity)actor.animatable).hurtTime == 0 ? 0.0 : ((LivingEntity)actor.animatable).hurtTime - actor.partialTick
      );
      setActorVariable(
         "query.invulnerable_ticks",
         actor -> ((LivingEntity)actor.animatable).invulnerableTime == 0 ? 0.0 : ((LivingEntity)actor.animatable).invulnerableTime - actor.partialTick
      );
      setActorVariable("query.is_baby", actor -> ((LivingEntity)actor.animatable).isBaby() ? 1.0 : 0.0);
      setActorVariable("query.is_sleeping", actor -> ((LivingEntity)actor.animatable).isSleeping() ? 1.0 : 0.0);
      setActorVariable("query.is_using_item", actor -> ((LivingEntity)actor.animatable).isUsingItem() ? 1.0 : 0.0);
      setActorVariable("query.is_wall_climbing", actor -> ((LivingEntity)actor.animatable).onClimbable() ? 1.0 : 0.0);
      setActorVariable("query.limb_swing", actor -> ((LivingEntity)actor.animatable).walkAnimation.position(actor.partialTick()));
      setActorVariable("query.limb_swing_amount", actor -> ((LivingEntity)actor.animatable).walkAnimation.speed(actor.partialTick()));
      setActorVariable(
         "query.main_hand_item_max_duration", actor -> ((LivingEntity)actor.animatable).getMainHandItem().getUseDuration((LivingEntity)actor.animatable)
      );
      setActorVariable(
         "query.main_hand_item_use_duration",
         actor -> ((LivingEntity)actor.animatable).getUsedItemHand() == InteractionHand.MAIN_HAND
            ? ((LivingEntity)actor.animatable).getTicksUsingItem() / 20.0 + actor.partialTick
            : 0.0
      );
      setActorVariable("query.max_health", actor -> ((LivingEntity)actor.animatable).getMaxHealth());
      setActorVariable("query.scale", actor -> ((LivingEntity)actor.animatable).getScale());
      setActorVariable(
         "query.sleep_rotation",
         actor -> Optional.ofNullable(((LivingEntity)actor.animatable).getBedOrientation()).<Float>map(Direction::toYRot).orElse(0.0F).floatValue()
      );
   }

   private static void setDefaultMobQueryValues() {
      setActorVariable(
         "query.can_climb", actor -> !((Mob)actor.animatable).isNoAi() && ((Mob)actor.animatable).getNavigation() instanceof WallClimberNavigation ? 1.0 : 0.0
      );
      setActorVariable(
         "query.can_fly", actor -> !((Mob)actor.animatable).isNoAi() && ((Mob)actor.animatable).getNavigation() instanceof FlyingPathNavigation ? 1.0 : 0.0
      );
      setActorVariable(
         "query.can_swim",
         actor -> (((Mob)actor.animatable).isNoAi() || !(((Mob)actor.animatable).getNavigation() instanceof WaterBoundPathNavigation))
               && !(((Mob)actor.animatable).getNavigation() instanceof AmphibiousPathNavigation)
            ? 0.0
            : 1.0
      );
      setActorVariable(
         "query.can_walk",
         actor -> (((Mob)actor.animatable).isNoAi() || !(((Mob)actor.animatable).getNavigation() instanceof GroundPathNavigation))
               && !(((Mob)actor.animatable).getNavigation() instanceof AmphibiousPathNavigation)
            ? 0.0
            : 1.0
      );
   }

   private static void setDefaultItemQueryValues() {
      setActorVariable("query.is_enchanted", actor -> actor.renderState.getGeckolibData(DataTickets.IS_ENCHANTED) ? 1.0 : 0.0);
      setActorVariable("query.is_stackable", actor -> actor.renderState.getGeckolibData(DataTickets.IS_STACKABLE) ? 1.0 : 0.0);
      setActorVariable("query.item_max_use_duration", actor -> actor.renderState.getGeckolibData(DataTickets.MAX_USE_DURATION).intValue());
      setActorVariable("query.max_durability", actor -> actor.renderState.getGeckolibData(DataTickets.MAX_DURABILITY).intValue());
      setActorVariable("query.remaining_durability", actor -> actor.renderState.getGeckolibData(DataTickets.REMAINING_DURABILITY).intValue());
   }

   static {
      setDefaultQueryValues();
   }

   public record Actor<T>(
      T animatable,
      GeoRenderState renderState,
      AnimationController<?> controller,
      double renderTime,
      float partialTick,
      Level level,
      Player clientPlayer,
      Vec3 cameraPos
   ) {
   }
}
