package me.fzzyhmstrs.fzzy_config.updates

import java.awt.Color
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KCallable
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.KTypeProjection
import kotlin.reflect.full.KClasses
import kotlin.reflect.jvm.KTypesJvm
import me.fzzyhmstrs.fzzy_config.FC
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.config.ConfigSection
import me.fzzyhmstrs.fzzy_config.util.TriState
import me.fzzyhmstrs.fzzy_config.util.Walkable
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedIdentifierMap
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedMap
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedSet
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedStringMap
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedIdentifier
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedRegistryType
import me.fzzyhmstrs.fzzy_config.validation.minecraft.ValidatedTagKey
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedAny
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedTriState
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedByte
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedLong
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedNumber
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedShort
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt.Restrict
import net.minecraft.core.DefaultedRegistry
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.material.Fluid
import org.jetbrains.annotations.NotNull

internal interface BasicValidationProvider {
   @JvmStatic
   BasicValidationProvider.Companion Companion = BasicValidationProvider.Companion.$$INSTANCE;

   public open fun basicValidationStrategy(input: Any?, inputType: KCallable<*>, fieldName: String): ValidatedField<*>? {
      try {
         val var21: ValidatedField
         if (input != null) {
            if (input is ValidatedField) {
               return input as ValidatedField<*>
            }

            if (input is Walkable && input !is ConfigSection) {
               return ValidatedAny<>(input)
            }

            val ktype: Class = input.getClass()
            if (ktype == intClass) {
               val var10000: ValidatedInt.Restrict = Companion.getIntRestrict(inputType.getAnnotations())
               var21 = if (var10000 == null)
                  ValidatedInt(input as Int)
                  else
                  ValidatedInt(
                     input as Int,
                     var10000.max,
                     var10000.min,
                     if ((var10000.max == Integer.MAX_VALUE || var10000.min == Integer.MIN_VALUE) && var10000.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var10000.type
                  )
               } else if (ktype == shortClass) {
               val var22: ValidatedShort.Restrict = Companion.getShortRestrict(inputType.getAnnotations())
               var21 = if (var22 == null)
                  ValidatedShort(input as java.lang.Short)
                  else
                  ValidatedShort(
                     input as java.lang.Short,
                     var22.max,
                     var22.min,
                     if ((var22.max == 32767 || var22.min == -32768) && var22.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var22.type
                  )
               } else if (ktype == byteClass) {
               val var24: ValidatedByte.Restrict = Companion.getByteRestrict(inputType.getAnnotations())
               var21 = if (var24 == null)
                  ValidatedByte(input as java.lang.Byte)
                  else
                  ValidatedByte(
                     input as java.lang.Byte,
                     var24.max,
                     var24.min,
                     if ((var24.max == 127 || var24.min == -128) && var24.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var24.type
                  )
               } else if (ktype == longClass) {
               val var26: ValidatedLong.Restrict = Companion.getLongRestrict(inputType.getAnnotations())
               var21 = if (var26 == null)
                  ValidatedLong(input as java.lang.Long)
                  else
                  ValidatedLong(
                     input as java.lang.Long,
                     var26.max,
                     var26.min,
                     if ((var26.max == java.lang.Long.MAX_VALUE || var26.min == java.lang.Long.MIN_VALUE) && var26.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var26.type
                  )
               } else if (ktype == doubleClass) {
               val var28: ValidatedDouble.Restrict = Companion.getDoubleRestrict(inputType.getAnnotations())
               var21 = if (var28 != null)
                  ValidatedDouble(
                     input as java.lang.Double,
                     var28.max,
                     var28.min,
                     if ((var28.max == java.lang.Double.MAX_VALUE || var28.min == -java.lang.Double.MIN_VALUE)
                           && var28.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var28.type
                  )
                  else
                  ValidatedDouble(input as java.lang.Double)
               } else if (ktype == floatClass) {
               val var30: ValidatedFloat.Restrict = Companion.getFloatRestrict(inputType.getAnnotations())
               var21 = if (var30 != null)
                  ValidatedFloat(
                     input as java.lang.Float,
                     var30.max,
                     var30.min,
                     if ((var30.max == java.lang.Float.MAX_VALUE || var30.min == -java.lang.Float.MIN_VALUE)
                           && var30.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var30.type
                  )
                  else
                  ValidatedFloat(input as java.lang.Float)
               } else if (ktype == booleanClass) {
               var21 = ValidatedBoolean(input as java.lang.Boolean)
            } else if (ktype == triStateClass) {
               var21 = ValidatedTriState(TriState.DEFAULT, null, 2, null)
            } else if (ktype == colorClass) {
               var21 = ValidatedColor(input as Color, false, 2, null)
            } else if (ktype == Identifier::class.java) {
               var21 = ValidatedIdentifier(input as Identifier)
            } else if (ktype == stringClass) {
               var21 = ValidatedString(input as java.lang.String)
            } else if (ktype == TagKey::class.java) {
               var21 = ValidatedTagKey(input as TagKey, null, 2, null)
            } else if (Item.class.isAssignableFrom(ktype)) {
               val var32: Item = input as Item
               val var10001: DefaultedRegistry = BuiltInRegistries.ITEM
               var21 = ValidatedRegistryType.of(var32, var10001 as Registry<Item>)
            } else if (Block.class.isAssignableFrom(ktype)) {
               val var33: Block = input as Block
               val var40: DefaultedRegistry = BuiltInRegistries.BLOCK
               var21 = ValidatedRegistryType.of(var33, var40 as Registry<Block>)
            } else if (EntityType.class.isAssignableFrom(ktype)) {
               val var34: EntityType = input as EntityType
               val var41: DefaultedRegistry = BuiltInRegistries.ENTITY_TYPE
               var21 = ValidatedRegistryType.of(var34, var41 as Registry<EntityType>)
            } else if (Fluid.class.isAssignableFrom(ktype)) {
               val var35: Fluid = input as Fluid
               val var42: DefaultedRegistry = BuiltInRegistries.FLUID
               var21 = ValidatedRegistryType.of(var35, var42 as Registry<Fluid>)
            } else {
               var21 = Companion.complexStrategy(input, inputType.getReturnType(), fieldName, inputType.getAnnotations())
            }
         } else {
            val var9: KType = inputType.getReturnType()
            val e: Class = JvmClassMappingKt.getJavaObjectType(KTypesJvm.getJvmErasure(var9))
            if (e == intClass) {
               var21 = ValidatedInt()
            } else if (e == shortClass) {
               var21 = ValidatedShort()
            } else if (e == byteClass) {
               var21 = ValidatedByte()
            } else if (e == longClass) {
               var21 = ValidatedLong()
            } else if (e == doubleClass) {
               var21 = ValidatedDouble()
            } else if (e == floatClass) {
               var21 = ValidatedFloat()
            } else if (e == booleanClass) {
               var21 = ValidatedBoolean()
            } else if (e == triStateClass) {
               var21 = ValidatedTriState(TriState.DEFAULT, null, 2, null)
            } else if (e == colorClass) {
               var21 = ValidatedColor(false, 1, null)
            } else if (e == Identifier::class.java) {
               var21 = ValidatedIdentifier()
            } else if (e == stringClass) {
               var21 = ValidatedString()
            } else if (Item.class.isAssignableFrom(e)) {
               val var36: DefaultedRegistry = BuiltInRegistries.ITEM
               var21 = ValidatedRegistryType.of(var36)
            } else if (Block.class.isAssignableFrom(e)) {
               val var37: DefaultedRegistry = BuiltInRegistries.BLOCK
               var21 = ValidatedRegistryType.of(var37)
            } else if (EntityType.class.isAssignableFrom(e)) {
               val var38: DefaultedRegistry = BuiltInRegistries.ENTITY_TYPE
               var21 = ValidatedRegistryType.of(var38)
            } else if (Fluid.class.isAssignableFrom(e)) {
               val var39: DefaultedRegistry = BuiltInRegistries.FLUID
               var21 = ValidatedRegistryType.of(var39)
            } else {
               var21 = Companion.complexStrategy(null, var9, fieldName, inputType.getAnnotations())
            }
         }

         return var21
      } catch (var8: java.lang.Throwable) {
         FC.INSTANCE.DEVLOG.error("Basic Validation Failed:")
         Companion.decorateError(fieldName, inputType, inputType.getAnnotations())
         FC.INSTANCE.DEVLOG.error("   > Possible Cause: ${var8.getMessage()}")
         return null
      }
   }

   public open fun basicValidationStrategy(input: Any?, inputType: KType, fieldName: String, annotations: List<Annotation>): ValidatedField<*>? {
      try {
         val var10000: ValidatedField
         if (input != null) {
            if (input is ValidatedField) {
               return input as ValidatedField<*>
            }

            if (input is Walkable && input !is ConfigSection) {
               return ValidatedAny<>(input)
            }

            val jot: Class = input.getClass()
            if (jot == booleanClass) {
               var10000 = ValidatedBoolean(input as java.lang.Boolean)
            } else if (jot == intClass) {
               val var21: ValidatedInt.Restrict = Companion.getIntRestrict(annotations)
               var10000 = if (var21 == null)
                  ValidatedInt(input as Int)
                  else
                  ValidatedInt(
                     input as Int,
                     var21.max,
                     var21.min,
                     if ((var21.max == Integer.MAX_VALUE || var21.min == Integer.MIN_VALUE) && var21.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var21.type
                  )
               } else if (jot == doubleClass) {
               val var23: ValidatedDouble.Restrict = Companion.getDoubleRestrict(annotations)
               var10000 = if (var23 != null)
                  ValidatedDouble(
                     input as java.lang.Double,
                     var23.max,
                     var23.min,
                     if ((var23.max == java.lang.Double.MAX_VALUE || var23.min == -java.lang.Double.MIN_VALUE)
                           && var23.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var23.type
                  )
                  else
                  ValidatedDouble(input as java.lang.Double)
               } else if (jot == floatClass) {
               val var25: ValidatedFloat.Restrict = Companion.getFloatRestrict(annotations)
               var10000 = if (var25 != null)
                  ValidatedFloat(
                     input as java.lang.Float,
                     var25.max,
                     var25.min,
                     if ((var25.max == java.lang.Float.MAX_VALUE || var25.min == -java.lang.Float.MIN_VALUE)
                           && var25.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var25.type
                  )
                  else
                  ValidatedFloat(input as java.lang.Float)
               } else if (jot == idClass) {
               var10000 = ValidatedIdentifier(input as Identifier)
            } else if (jot == stringClass) {
               var10000 = ValidatedString(input as java.lang.String)
            } else if (jot == tagClass) {
               var10000 = ValidatedTagKey(input as TagKey, null, 2, null)
            } else if (jot == shortClass) {
               val var27: ValidatedShort.Restrict = Companion.getShortRestrict(annotations)
               var10000 = if (var27 == null)
                  ValidatedShort(input as java.lang.Short)
                  else
                  ValidatedShort(
                     input as java.lang.Short,
                     var27.max,
                     var27.min,
                     if ((var27.max == 32767 || var27.min == -32768) && var27.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var27.type
                  )
               } else if (jot == byteClass) {
               val var29: ValidatedByte.Restrict = Companion.getByteRestrict(annotations)
               var10000 = if (var29 == null)
                  ValidatedByte(input as java.lang.Byte)
                  else
                  ValidatedByte(
                     input as java.lang.Byte,
                     var29.max,
                     var29.min,
                     if ((var29.max == 127 || var29.min == -128) && var29.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var29.type
                  )
               } else if (jot == longClass) {
               val var31: ValidatedLong.Restrict = Companion.getLongRestrict(annotations)
               var10000 = if (var31 == null)
                  ValidatedLong(input as java.lang.Long)
                  else
                  ValidatedLong(
                     input as java.lang.Long,
                     var31.max,
                     var31.min,
                     if ((var31.max == java.lang.Long.MAX_VALUE || var31.min == java.lang.Long.MIN_VALUE) && var31.type === ValidatedNumber.WidgetType.SLIDER)
                        ValidatedNumber.WidgetType.TEXTBOX
                        else
                        var31.type
                  )
               } else if (jot == colorClass) {
               var10000 = ValidatedColor(input as Color, false, 2, null)
            } else if (triStateClass.isAssignableFrom(jot)) {
               var10000 = ValidatedTriState(TriState.DEFAULT, null, 2, null)
            } else if (itemClass.isAssignableFrom(jot)) {
               val var33: Item = input as Item
               val var10001: DefaultedRegistry = BuiltInRegistries.ITEM
               var10000 = ValidatedRegistryType.of(var33, var10001 as Registry<Item>)
            } else if (blockClass.isAssignableFrom(jot)) {
               val var34: Block = input as Block
               val var41: DefaultedRegistry = BuiltInRegistries.BLOCK
               var10000 = ValidatedRegistryType.of(var34, var41 as Registry<Block>)
            } else if (entityClass.isAssignableFrom(jot)) {
               val var35: EntityType = input as EntityType
               val var42: DefaultedRegistry = BuiltInRegistries.ENTITY_TYPE
               var10000 = ValidatedRegistryType.of(var35, var42 as Registry<EntityType>)
            } else if (fluidClass.isAssignableFrom(jot)) {
               val var36: Fluid = input as Fluid
               val var43: DefaultedRegistry = BuiltInRegistries.FLUID
               var10000 = ValidatedRegistryType.of(var36, var43 as Registry<Fluid>)
            } else {
               var10000 = Companion.complexStrategy(input, inputType, fieldName, annotations)
            }
         } else {
            val var10: Class = JvmClassMappingKt.getJavaObjectType(KTypesJvm.getJvmErasure(inputType))
            if (var10 == booleanClass) {
               var10000 = ValidatedBoolean()
            } else if (var10 == intClass) {
               var10000 = ValidatedInt()
            } else if (var10 == doubleClass) {
               var10000 = ValidatedDouble()
            } else if (var10 == floatClass) {
               var10000 = ValidatedFloat()
            } else if (var10 == triStateClass) {
               var10000 = ValidatedTriState(TriState.DEFAULT, null, 2, null)
            } else if (var10 == idClass) {
               var10000 = ValidatedIdentifier()
            } else if (var10 == stringClass) {
               var10000 = ValidatedString()
            } else if (var10 == longClass) {
               var10000 = ValidatedLong()
            } else if (var10 == shortClass) {
               var10000 = ValidatedShort()
            } else if (var10 == byteClass) {
               var10000 = ValidatedByte()
            } else if (var10 == colorClass) {
               var10000 = ValidatedColor(false, 1, null)
            } else if (triStateClass.isAssignableFrom(var10)) {
               var10000 = ValidatedTriState(TriState.DEFAULT, null, 2, null)
            } else if (itemClass.isAssignableFrom(var10)) {
               val var37: DefaultedRegistry = BuiltInRegistries.ITEM
               var10000 = ValidatedRegistryType.of(var37)
            } else if (blockClass.isAssignableFrom(var10)) {
               val var38: DefaultedRegistry = BuiltInRegistries.BLOCK
               var10000 = ValidatedRegistryType.of(var38)
            } else if (entityClass.isAssignableFrom(var10)) {
               val var39: DefaultedRegistry = BuiltInRegistries.ENTITY_TYPE
               var10000 = ValidatedRegistryType.of(var39)
            } else if (fluidClass.isAssignableFrom(var10)) {
               val var40: DefaultedRegistry = BuiltInRegistries.FLUID
               var10000 = ValidatedRegistryType.of(var40)
            } else {
               var10000 = Companion.complexStrategy(null, inputType, fieldName, annotations)
            }
         }

         return var10000
      } catch (var9: java.lang.Throwable) {
         FC.INSTANCE.DEVLOG.error("Basic Validation Failed: ")
         Companion.decorateError(fieldName, inputType, annotations)
         FC.INSTANCE.DEVLOG.error("   > Possible Cause: ${var9.getMessage()} ")
         return null
      }
   }

   @SourceDebugExtension(["SMAP\nBasicValidationProvider.kt\nKotlin\n*S Kotlin\n*F\n+ 1 BasicValidationProvider.kt\nme/fzzyhmstrs/fzzy_config/updates/BasicValidationProvider$Companion\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,413:1\n1#2:414\n296#3,2:415\n296#3,2:417\n296#3,2:419\n296#3,2:421\n296#3,2:423\n296#3,2:425\n*S KotlinDebug\n*F\n+ 1 BasicValidationProvider.kt\nme/fzzyhmstrs/fzzy_config/updates/BasicValidationProvider$Companion\n*L\n361#1:415,2\n364#1:417,2\n367#1:419,2\n370#1:421,2\n373#1:423,2\n376#1:425,2\n*E\n"])
   public companion object {
      @JvmField
      @NotNull
      public final val intClass: Class<Integer>

      @JvmField
      @NotNull
      public final val shortClass: Class<java.lang.Short>

      @JvmField
      @NotNull
      public final val byteClass: Class<java.lang.Byte>

      @JvmField
      @NotNull
      public final val longClass: Class<java.lang.Long>

      @JvmField
      @NotNull
      public final val doubleClass: Class<java.lang.Double>

      @JvmField
      @NotNull
      public final val floatClass: Class<java.lang.Float>

      @JvmField
      @NotNull
      public final val booleanClass: Class<java.lang.Boolean>

      @JvmField
      @NotNull
      public final val triStateClass: Class<TriState>

      @JvmField
      @NotNull
      public final val colorClass: Class<Color>

      @JvmField
      @NotNull
      public final val stringClass: Class<java.lang.String>

      @JvmField
      @NotNull
      public final val idClass: Class<Identifier>

      @JvmField
      @NotNull
      public final val tagClass: Class<TagKey<*>>

      @JvmField
      @NotNull
      public final val itemClass: Class<Item>

      @JvmField
      @NotNull
      public final val blockClass: Class<Block>

      @JvmField
      @NotNull
      public final val entityClass: Class<EntityType<*>>

      @JvmField
      @NotNull
      public final val fluidClass: Class<Fluid>

      private fun decorateError(fieldName: String, inputType: Any, annotations: List<Annotation>) {
         FC.INSTANCE.DEVLOG.error("   > (This error will only show inside development environments)")
         FC.INSTANCE.DEVLOG.error("   > Field: $fieldName")
         FC.INSTANCE.DEVLOG.error("   > Type: $inputType")
         FC.INSTANCE.DEVLOG.error("   > Annotations: $annotations")
      }

      public fun complexStrategy(input: Any?, type: KType, fieldName: String, annotations: List<Annotation>): ValidatedField<*>? {
         try {
            val clazz: KClass = KTypesJvm.getJvmErasure(type)
            if (JvmClassMappingKt.getJavaObjectType(clazz).isEnum()) {
               return if ((input as? java.lang.Enum) != null) ValidatedEnum(input as? java.lang.Enum, null, 2, null) else null
            } else if (KClasses.isSubclassOf(clazz, java.util.List::class)) {
               val var26: KType = (type.getArguments().get(0) as KTypeProjection).getType()
               label129@
               if (var26 == null) {
                  return null
               } else {
                  val var27: ValidatedField = UpdateManager.Base.basicValidationStrategy(null, var26, fieldName, annotations)
                  return if (var27 == null)
                     null
                     else
                     ValidatedList.Companion.tryMake$fzzy_config(if (input != null) input as java.util.List else CollectionsKt.emptyList(), var27)
                  }
            } else if (KClasses.isSubclassOf(clazz, java.util.Set::class)) {
               val var24: KType = (type.getArguments().get(0) as KTypeProjection).getType()
               label130@
               if (var24 == null) {
                  return null
               } else {
                  val var25: ValidatedField = UpdateManager.Base.basicValidationStrategy(null, var24, fieldName, annotations)
                  return if (var25 == null)
                     null
                     else
                     ValidatedSet.Companion.tryMake$fzzy_config(if (input != null) input as java.util.Set else SetsKt.emptySet(), var25)
                  }
            } else if (KClasses.isSubclassOf(clazz, java.util.Map::class)) {
               var var10000: KType = (type.getArguments().get(0) as KTypeProjection).getType()
               if (var10000 == null) {
                  return null
               } else {
                  val var21: ValidatedField = UpdateManager.Base.basicValidationStrategy(null, var10000, fieldName, annotations)
                  if (var21 == null) {
                     return null
                  } else {
                     var10000 = (type.getArguments().get(1) as KTypeProjection).getType()
                     if (var10000 == null) {
                        return null
                     } else {
                        val var23: ValidatedField = UpdateManager.Base.basicValidationStrategy(null, var10000, fieldName, annotations)
                        if (var23 == null) {
                           return null
                        } else {
                           return if (JvmClassMappingKt.getJavaObjectType(KTypesJvm.getJvmErasure(var10000)).isInstance(""))
                              ValidatedStringMap.Companion.tryMake$fzzy_config(if (input != null) input as java.util.Map else MapsKt.emptyMap(), var21, var23)
                              else
                              (
                                 if (JvmClassMappingKt.getJavaObjectType(KTypesJvm.getJvmErasure(var10000)).isInstance(Fzzy_configKt.fcId("i")))
                                    ValidatedIdentifierMap.Companion
                                       .tryMake$fzzy_config(if (input != null) input as java.util.Map else MapsKt.emptyMap(), var21, var23)
                                    else
                                    ValidatedMap.Companion.tryMake$fzzy_config(if (input != null) input as java.util.Map else MapsKt.emptyMap(), var21, var23)
                              )
                           }
                     }
                  }
               }
            } else {
               FC.INSTANCE.DEVLOG.error("Setting isn't eligible for automatic validation")
               this.decorateError(fieldName, type, annotations)
               return null
            }
         } catch (var12: java.lang.Throwable) {
            throw ReflectiveOperationException("Error caught while performing complex validation creation", var12)
         }
      }

      public fun getIntRestrict(annotations: List<Annotation>): Restrict? {
         val var5: java.util.Iterator = annotations.iterator()

         var var10000: Any
         while (true) {
            if (var5.hasNext()) {
               val `element$iv`: Any = var5.next()
               if ((`element$iv` as java.lang.annotation.Annotation) !is ValidatedInt.Restrict) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         return var10000 as? ValidatedInt.Restrict
      }

      public fun getByteRestrict(annotations: List<Annotation>): me.fzzyhmstrs.fzzy_config.validation.number.ValidatedByte.Restrict? {
         val var5: java.util.Iterator = annotations.iterator()

         var var10000: Any
         while (true) {
            if (var5.hasNext()) {
               val `element$iv`: Any = var5.next()
               if ((`element$iv` as java.lang.annotation.Annotation) !is ValidatedByte.Restrict) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         return var10000 as? ValidatedByte.Restrict
      }

      public fun getShortRestrict(annotations: List<Annotation>): me.fzzyhmstrs.fzzy_config.validation.number.ValidatedShort.Restrict? {
         val var5: java.util.Iterator = annotations.iterator()

         var var10000: Any
         while (true) {
            if (var5.hasNext()) {
               val `element$iv`: Any = var5.next()
               if ((`element$iv` as java.lang.annotation.Annotation) !is ValidatedShort.Restrict) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         return var10000 as? ValidatedShort.Restrict
      }

      public fun getLongRestrict(annotations: List<Annotation>): me.fzzyhmstrs.fzzy_config.validation.number.ValidatedLong.Restrict? {
         val var5: java.util.Iterator = annotations.iterator()

         var var10000: Any
         while (true) {
            if (var5.hasNext()) {
               val `element$iv`: Any = var5.next()
               if ((`element$iv` as java.lang.annotation.Annotation) !is ValidatedLong.Restrict) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         return var10000 as? ValidatedLong.Restrict
      }

      public fun getDoubleRestrict(annotations: List<Annotation>): me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble.Restrict? {
         val var5: java.util.Iterator = annotations.iterator()

         var var10000: Any
         while (true) {
            if (var5.hasNext()) {
               val `element$iv`: Any = var5.next()
               if ((`element$iv` as java.lang.annotation.Annotation) !is ValidatedDouble.Restrict) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         return var10000 as? ValidatedDouble.Restrict
      }

      public fun getFloatRestrict(annotations: List<Annotation>): me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat.Restrict? {
         val var5: java.util.Iterator = annotations.iterator()

         var var10000: Any
         while (true) {
            if (var5.hasNext()) {
               val `element$iv`: Any = var5.next()
               if ((`element$iv` as java.lang.annotation.Annotation) !is ValidatedFloat.Restrict) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         return var10000 as? ValidatedFloat.Restrict
      }
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @Deprecated
      @JvmStatic
      fun basicValidationStrategy(`$this`: BasicValidationProvider, input: Any?, inputType: KCallable<*>, fieldName: java.lang.String): ValidatedField<*> {
         `$this`.basicValidationStrategy(input, inputType, fieldName)
      }

      @Deprecated
      @JvmStatic
      fun basicValidationStrategy(
         `$this`: BasicValidationProvider,
         input: Any?,
         inputType: KType,
         fieldName: java.lang.String,
         annotations: MutableList<java.lang.annotation.Annotation>
      ): ValidatedField<*> {
         `$this`.basicValidationStrategy(input, inputType, fieldName, annotations)
      }
   }
}
