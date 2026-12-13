package me.fzzyhmstrs.fzzy_config.validation.misc

import com.mojang.serialization.DataResult
import java.lang.ref.SoftReference
import java.util.ArrayList
import java.util.Locale
import java.util.function.Function
import java.util.function.UnaryOperator
import kotlin.jvm.internal.SourceDebugExtension
import me.fzzyhmstrs.fzzy_config.Fzzy_configKt
import me.fzzyhmstrs.fzzy_config.entry.EntryValidator
import me.fzzyhmstrs.fzzy_config.screen.context.ContextInput
import me.fzzyhmstrs.fzzy_config.screen.context.ContextType
import me.fzzyhmstrs.fzzy_config.screen.context.FzzyKeybind
import me.fzzyhmstrs.fzzy_config.screen.context.FzzyKeybindCompound
import me.fzzyhmstrs.fzzy_config.screen.context.FzzyKeybindSimple
import me.fzzyhmstrs.fzzy_config.screen.context.FzzyKeybindUnbound
import me.fzzyhmstrs.fzzy_config.screen.internal.ConfigScreen
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutClickableWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.LayoutWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureIds
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureProvider
import me.fzzyhmstrs.fzzy_config.screen.widget.TextureSet
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomButtonWidget
import me.fzzyhmstrs.fzzy_config.screen.widget.custom.CustomPressableWidget
import me.fzzyhmstrs.fzzy_config.util.FcText
import me.fzzyhmstrs.fzzy_config.util.PortingUtils
import me.fzzyhmstrs.fzzy_config.util.TomlOps
import me.fzzyhmstrs.fzzy_config.util.TriState
import me.fzzyhmstrs.fzzy_config.util.ValidationResult
import me.fzzyhmstrs.fzzy_config.util.style.StringReader
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.peanuuutz.tomlkt.TomlArray
import net.peanuuutz.tomlkt.TomlElement
import net.peanuuutz.tomlkt.TomlElementBuildersKt
import net.peanuuutz.tomlkt.TomlElementKt
import net.peanuuutz.tomlkt.TomlLiteral
import net.peanuuutz.tomlkt.TomlNull
import net.peanuuutz.tomlkt.TomlTable
import net.peanuuutz.tomlkt.TomlTableBuilder
import org.jetbrains.annotations.ApiStatus.Internal

public open class ValidatedKeybind(defaultValue: FzzyKeybind) : ValidatedField(defaultValue, null, 2), ContextType.Relevant {
   private final val modifierHandler: ValidatedTriState = ValidatedTriState(TriState.DEFAULT, null, 2, null)

   public constructor() : this(FzzyKeybindUnbound.INSTANCE)
   public constructor(keyCode: Int, type: ContextInput) : this(FzzyKeybindSimple(keyCode, type, TriState.DEFAULT, TriState.DEFAULT, TriState.DEFAULT))
   public constructor(keyCode: Int, type: ContextInput, ctrl: Boolean, shift: Boolean, alt: Boolean) : this(FzzyKeybindSimple(keyCode, type, ctrl, shift, alt))
   public constructor(operator: UnaryOperator<FzzyKeybind.Builder>) : this(operator.apply(FzzyKeybind.Builder()).build())
   @Internal
   public override fun deserialize(toml: TomlElement, fieldName: String): ValidationResult<FzzyKeybind> {
      var kbs: ValidationResult
      try {
         val var10000: ValidationResult
         if (toml is TomlTable) {
            val var17: TomlTable = TomlElementKt.asTomlTable(toml)
            val var18: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion
               .createMutable("Error(s) found deserializing simple keybind [$fieldName]")
               var var24: TomlElement = var17.get("ctrl") as TomlElement
            if (var24 == null) {
               var24 = TomlNull.INSTANCE as TomlElement
            }

            var var25: TomlElement = var17.get("shift") as TomlElement
            if (var25 == null) {
               var25 = TomlNull.INSTANCE as TomlElement
            }

            var var26: TomlElement = var17.get("alt") as TomlElement
            if (var26 == null) {
               var26 = TomlNull.INSTANCE as TomlElement
            }

            var var27: TomlElement = var17.get("type") as TomlElement
            if (var27 == null) {
               var27 = TomlNull.INSTANCE as TomlElement
            }

            var var28: TomlElement = var17.get("key") as TomlElement
            if (var28 == null) {
               var28 = TomlNull.INSTANCE as TomlElement
            }

            val ctrlResult: ValidationResult = ValidationResult.Companion
               .attachTo(this.modifierHandler.deserializeEntry(var24, "$fieldName.ctrl", (byte)65), var18)
               val shiftResult: ValidationResult = ValidationResult.Companion
               .attachTo(this.modifierHandler.deserializeEntry(var25, "$fieldName.shift", (byte)65), var18)
               val altResult: ValidationResult = ValidationResult.Companion
               .attachTo(this.modifierHandler.deserializeEntry(var26, "$fieldName.alt", (byte)65), var18)
               val var29: ValidationResult.Companion = ValidationResult.Companion
            val var10001: ValidationResult.Companion = ValidationResult.Companion
            val var10002: DataResult = ContextInput.Companion.CODEC.parse(TomlOps.Companion.INSTANCE, var27)
            val typeResult: ValidationResult = var29.attachTo(var10001.mapDataResult(var10002, ContextInput.KEYBOARD), var18)
            val keyResult: ValidationResult = ValidationResult.Companion.attachTo(Companion.deserializeKey(var28), var18)
            val var30: ValidationResult.Companion = ValidationResult.Companion
            val var10003: Int = (keyResult.get() as java.lang.Number).intValue()
            val var10004: Any = typeResult.get()
            var10000 = var30.ofMutable(
               FzzyKeybindSimple(var10003, var10004 as ContextInput, ctrlResult.get() as TriState, shiftResult.get() as TriState, altResult.get() as TriState),
               var18
            )
         } else if (toml !is TomlArray) {
            if (toml is TomlLiteral) {
               val var23: java.lang.String = (toml as TomlLiteral).toString().toLowerCase(Locale.ROOT)
               var10000 = if (var23 == "unbound")
                  ValidationResult.Companion.success(FzzyKeybindUnbound.INSTANCE)
                  else
                  ValidationResult.Companion.map(Companion.deserializeKeyTyped(toml), { it: Pair ->
                     FzzyKeybindSimple((it.getSecond() as java.lang.Number).intValue(), it.getFirst() as ContextInput, false, false, false) as FzzyKeybind
                  })
               } else {
               var10000 = ValidationResult.Companion.error$default(
                  ValidationResult.Companion,
                  this.getStoredValue(),
                  ValidationResult.Errors.INSTANCE.INVALID,
                  "Invalid TOML representation of Keybind $fieldName. Expected keybind table, list of keybinds, integer or keycode matching a keybind, or 'unbound'",
                  null,
                  8,
                  null
               )
            }
         } else {
            val var16: java.util.List = ArrayList()
            val e: ValidationResult.ErrorEntry.Mutable = ValidationResult.Companion.createMutable("Error(s) found deserializing compound keybind [$fieldName]")
            val ctrlToml: java.util.Iterator = (TomlElementKt.asTomlArray(toml) as java.lang.Iterable).iterator()
            var shiftToml: Int = 0

            while (ctrlToml.hasNext()) {
               var16.add(ValidationResult.Companion.attachTo(this.deserialize(ctrlToml.next() as TomlElement, "fieldName @index:${shiftToml++}"), e).get())
            }

            var10000 = ValidationResult.Companion.ofMutable(FzzyKeybindCompound(var16), e)
         }

         kbs = var10000
      } catch (var15: java.lang.Throwable) {
         kbs = ValidationResult.Companion
            .error(this.getStoredValue(), ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Exception deserializing Keybind [$fieldName]", var15)
         }

      return kbs
   }

   @Internal
   public open fun serialize(input: FzzyKeybind): ValidationResult<TomlElement> {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
      //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
      //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
      //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:288)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
      //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc_w "input"
      // 004: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 007: aload 1
      // 008: astore 2
      // 009: aload 2
      // 00a: instanceof me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple
      // 00d: ifeq 11f
      // 010: new net/peanuuutz/tomlkt/TomlTableBuilder
      // 013: dup
      // 014: bipush 4
      // 015: invokespecial net/peanuuutz/tomlkt/TomlTableBuilder.<init> (I)V
      // 018: astore 3
      // 019: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 01c: ldc_w "Errors encountered serializing simple keybind"
      // 01f: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.createMutable (Ljava/lang/String;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;
      // 022: astore 4
      // 024: aload 3
      // 025: ldc "ctrl"
      // 027: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 02a: aload 0
      // 02b: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind.modifierHandler Lme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedTriState;
      // 02e: aload 1
      // 02f: checkcast me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple
      // 032: invokevirtual me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple.getCtrl ()Lme/fzzyhmstrs/fzzy_config/util/TriState;
      // 035: bipush 1
      // 036: invokevirtual me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedTriState.serializeEntry (Ljava/lang/Object;B)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 039: aload 4
      // 03b: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.attachTo (Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 03e: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult.get ()Ljava/lang/Object;
      // 041: checkcast net/peanuuutz/tomlkt/TomlElement
      // 044: aconst_null
      // 045: bipush 4
      // 046: aconst_null
      // 047: invokestatic net/peanuuutz/tomlkt/TomlTableBuilder.element$default (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;Ljava/util/List;ILjava/lang/Object;)V
      // 04a: aload 3
      // 04b: ldc "shift"
      // 04d: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 050: aload 0
      // 051: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind.modifierHandler Lme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedTriState;
      // 054: aload 1
      // 055: checkcast me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple
      // 058: invokevirtual me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple.getShift ()Lme/fzzyhmstrs/fzzy_config/util/TriState;
      // 05b: bipush 1
      // 05c: invokevirtual me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedTriState.serializeEntry (Ljava/lang/Object;B)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 05f: aload 4
      // 061: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.attachTo (Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 064: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult.get ()Ljava/lang/Object;
      // 067: checkcast net/peanuuutz/tomlkt/TomlElement
      // 06a: aconst_null
      // 06b: bipush 4
      // 06c: aconst_null
      // 06d: invokestatic net/peanuuutz/tomlkt/TomlTableBuilder.element$default (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;Ljava/util/List;ILjava/lang/Object;)V
      // 070: aload 3
      // 071: ldc "alt"
      // 073: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 076: aload 0
      // 077: getfield me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind.modifierHandler Lme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedTriState;
      // 07a: aload 1
      // 07b: checkcast me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple
      // 07e: invokevirtual me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple.getAlt ()Lme/fzzyhmstrs/fzzy_config/util/TriState;
      // 081: bipush 1
      // 082: invokevirtual me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedTriState.serializeEntry (Ljava/lang/Object;B)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 085: aload 4
      // 087: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.attachTo (Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 08a: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult.get ()Ljava/lang/Object;
      // 08d: checkcast net/peanuuutz/tomlkt/TomlElement
      // 090: aconst_null
      // 091: bipush 4
      // 092: aconst_null
      // 093: invokestatic net/peanuuutz/tomlkt/TomlTableBuilder.element$default (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;Ljava/util/List;ILjava/lang/Object;)V
      // 096: aload 3
      // 097: ldc "type"
      // 099: getstatic me/fzzyhmstrs/fzzy_config/screen/context/ContextInput.Companion Lme/fzzyhmstrs/fzzy_config/screen/context/ContextInput$Companion;
      // 09c: invokevirtual me/fzzyhmstrs/fzzy_config/screen/context/ContextInput$Companion.getCODEC ()Lcom/mojang/serialization/Codec;
      // 09f: getstatic me/fzzyhmstrs/fzzy_config/util/TomlOps.Companion Lme/fzzyhmstrs/fzzy_config/util/TomlOps$Companion;
      // 0a2: invokevirtual me/fzzyhmstrs/fzzy_config/util/TomlOps$Companion.getINSTANCE ()Lme/fzzyhmstrs/fzzy_config/util/TomlOps;
      // 0a5: checkcast com/mojang/serialization/DynamicOps
      // 0a8: aload 1
      // 0a9: checkcast me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple
      // 0ac: invokevirtual me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple.getType ()Lme/fzzyhmstrs/fzzy_config/screen/context/ContextInput;
      // 0af: invokeinterface com/mojang/serialization/Codec.encodeStart (Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Lcom/mojang/serialization/DataResult; 3
      // 0b4: invokestatic java/util/function/Function.identity ()Ljava/util/function/Function;
      // 0b7: invokedynamic invoke ()Lkotlin/jvm/functions/Function1; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind.serialize$lambda$0 (Lcom/mojang/serialization/DataResult$Error;)Lnet/peanuuutz/tomlkt/TomlElement;, (Lcom/mojang/serialization/DataResult$Error;)Lnet/peanuuutz/tomlkt/TomlElement; ]
      // 0bc: invokedynamic apply (Lkotlin/jvm/functions/Function1;)Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind.serialize$lambda$1 (Lkotlin/jvm/functions/Function1;Ljava/lang/Object;)Lnet/peanuuutz/tomlkt/TomlElement;, (Ljava/lang/Object;)Lnet/peanuuutz/tomlkt/TomlElement; ]
      // 0c1: invokeinterface com/mojang/serialization/DataResult.mapOrElse (Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/lang/Object; 3
      // 0c6: dup
      // 0c7: ldc_w "mapOrElse(...)"
      // 0ca: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 0cd: checkcast net/peanuuutz/tomlkt/TomlElement
      // 0d0: bipush 1
      // 0d1: anewarray 452
      // 0d4: astore 5
      // 0d6: aload 5
      // 0d8: bipush 0
      // 0d9: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
      // 0dc: dup
      // 0dd: ldc_w "'keyboard' or 'mouse'"
      // 0e0: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
      // 0e3: aastore
      // 0e4: aload 5
      // 0e6: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
      // 0e9: aload 3
      // 0ea: ldc "key"
      // 0ec: getstatic me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind.Companion Lme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$Companion;
      // 0ef: aload 1
      // 0f0: checkcast me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple
      // 0f3: invokevirtual me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindSimple.getInputCode ()I
      // 0f6: invokestatic me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$Companion.access$serialize (Lme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$Companion;I)Lnet/peanuuutz/tomlkt/TomlElement;
      // 0f9: bipush 1
      // 0fa: anewarray 452
      // 0fd: astore 5
      // 0ff: aload 5
      // 101: bipush 0
      // 102: new me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0
      // 105: dup
      // 106: ldc_w "String representation of the key, or the integer keycode\nConvert minecraft names: 'key.keyboard.pause' -> 'pause' or 'key.mouse.right' -> 'mouse.right'."
      // 109: invokespecial me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$annotationImpl$net_peanuuutz_tomlkt_TomlComment$0.<init> (Ljava/lang/String;)V
      // 10c: aastore
      // 10d: aload 5
      // 10f: invokestatic net/peanuuutz/tomlkt/TomlElementBuildersKt.element (Lnet/peanuuutz/tomlkt/TomlTableBuilder;Ljava/lang/Object;Lnet/peanuuutz/tomlkt/TomlElement;[Ljava/lang/annotation/Annotation;)V
      // 112: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 115: aload 3
      // 116: invokevirtual net/peanuuutz/tomlkt/TomlTableBuilder.build ()Lnet/peanuuutz/tomlkt/TomlTable;
      // 119: aload 4
      // 11b: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.ofMutable (Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 11e: areturn
      // 11f: aload 2
      // 120: instanceof me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindCompound
      // 123: ifeq 194
      // 126: new net/peanuuutz/tomlkt/TomlArrayBuilder
      // 129: dup
      // 12a: aload 1
      // 12b: checkcast me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindCompound
      // 12e: invokevirtual me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindCompound.getKeybinds ()Ljava/util/List;
      // 131: invokeinterface java/util/List.size ()I 1
      // 136: invokespecial net/peanuuutz/tomlkt/TomlArrayBuilder.<init> (I)V
      // 139: astore 3
      // 13a: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 13d: ldc_w "Errors encountered serializing compound keybind"
      // 140: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.createMutable (Ljava/lang/String;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;
      // 143: astore 4
      // 145: aload 1
      // 146: checkcast me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindCompound
      // 149: invokevirtual me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindCompound.getKeybinds ()Ljava/util/List;
      // 14c: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
      // 151: astore 5
      // 153: aload 5
      // 155: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 15a: ifeq 187
      // 15d: aload 5
      // 15f: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 164: checkcast me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybind
      // 167: astore 6
      // 169: aload 3
      // 16a: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 16d: aload 0
      // 16e: aload 6
      // 170: invokevirtual me/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind.serialize (Lme/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybind;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 173: aload 4
      // 175: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.attachTo (Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 178: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult.get ()Ljava/lang/Object;
      // 17b: checkcast net/peanuuutz/tomlkt/TomlElement
      // 17e: aconst_null
      // 17f: bipush 2
      // 180: aconst_null
      // 181: invokestatic net/peanuuutz/tomlkt/TomlArrayBuilder.element$default (Lnet/peanuuutz/tomlkt/TomlArrayBuilder;Lnet/peanuuutz/tomlkt/TomlElement;Ljava/util/List;ILjava/lang/Object;)V
      // 184: goto 153
      // 187: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 18a: aload 3
      // 18b: invokevirtual net/peanuuutz/tomlkt/TomlArrayBuilder.build ()Lnet/peanuuutz/tomlkt/TomlArray;
      // 18e: aload 4
      // 190: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.ofMutable (Ljava/lang/Object;Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$ErrorEntry$Mutable;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 193: areturn
      // 194: aload 2
      // 195: getstatic me/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindUnbound.INSTANCE Lme/fzzyhmstrs/fzzy_config/screen/context/FzzyKeybindUnbound;
      // 198: invokestatic kotlin/jvm/internal/Intrinsics.areEqual (Ljava/lang/Object;Ljava/lang/Object;)Z
      // 19b: ifeq 1ab
      // 19e: getstatic me/fzzyhmstrs/fzzy_config/util/ValidationResult.Companion Lme/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion;
      // 1a1: ldc_w "unbound"
      // 1a4: invokestatic net/peanuuutz/tomlkt/TomlElementKt.TomlLiteral (Ljava/lang/String;)Lnet/peanuuutz/tomlkt/TomlLiteral;
      // 1a7: invokevirtual me/fzzyhmstrs/fzzy_config/util/ValidationResult$Companion.success (Ljava/lang/Object;)Lme/fzzyhmstrs/fzzy_config/util/ValidationResult;
      // 1aa: areturn
      // 1ab: new kotlin/NoWhenBranchMatchedException
      // 1ae: dup
      // 1af: invokespecial kotlin/NoWhenBranchMatchedException.<init> ()V
      // 1b2: athrow
   }

   @Internal
   protected override fun trySetFromString(input: String?) {
      if (input != null) {
         val reader: StringReader = StringReader(input, 0, false, 6, null)
         var spaceIndex: Int = reader.peekTo({ it: Character ->
            it == ' ' || it == '+' || it == '-'
         })
         var key2Int: java.util.Map = key2int.get()
         if (key2Int == null || key2Int.isEmpty()) {
            key2Int = Companion.initKey2Int()
         }

         if (spaceIndex == null) {
            val var17: java.lang.String = input.toLowerCase(Locale.ROOT)
            val var18: Int = key2Int.get(var17) as Int
            if (var18 != null) {
               val var14: Int = var18
               this.trySet(FzzyKeybindSimple(var14, if (0 <= var14 && var14 < 8) ContextInput.MOUSE else ContextInput.KEYBOARD, false, false, false))
            }
         } else {
            var var12: Boolean = false
            var shift: Boolean = false
            var alt: Boolean = false

            while (spaceIndex != null) {
               val fragment: java.lang.String = StringsKt.trim(reader.readTo(spaceIndex - 1)).toString()
               if (fragment.length() != 0 && !(fragment == "+") && !(fragment == "-")) {
                  val var10000: java.lang.String = input.toLowerCase(Locale.ROOT)
                  val var16: Int = key2Int.get(var10000) as Int
                  if (var16 == null) {
                     return
                  }

                  val var10: Int = var16
                  when (var10) {
                     340, 344 -> {
                        shift = true
                        spaceIndex = reader.peekTo({ it: Character ->
                           it == ' '
                        })
                        continue
                     }
                     341, 345 -> {
                        var12 = true
                        spaceIndex = reader.peekTo({ it: Character ->
                           it == ' '
                        })
                        continue
                     }
                     342, 346 -> {
                        alt = true
                        spaceIndex = reader.peekTo({ it: Character ->
                           it == ' '
                        })
                        continue
                     }
                     343 -> this.trySet(FzzyKeybindSimple(var10, if (0 <= var10 && var10 < 8) ContextInput.MOUSE else ContextInput.KEYBOARD, var12, shift, alt))
                     else -> this.trySet(
                           FzzyKeybindSimple(var10, if (0 <= var10 && var10 < 8) ContextInput.MOUSE else ContextInput.KEYBOARD, var12, shift, alt)
                        )
                  }
               } else {
                  spaceIndex = reader.peekTo({ it: Character ->
                     it == ' '
                  })
               }
            }
         }
      }
   }

   @Internal
   public override fun widgetEntry(choicePredicate: ChoiceValidator<FzzyKeybind>): AbstractWidget {
      val layout: LayoutWidget = LayoutWidget.Builder().paddingBoth(0).spacingBoth(0).build()
      val keybindWidget: ValidatedKeybind.KeybindWidget = ValidatedKeybind.KeybindWidget()
      layout.add("textbox", keybindWidget as LayoutElement, LayoutWidget.Position.Impl.LEFT, LayoutWidget.Position.Impl.ALIGN_LEFT_AND_JUSTIFY)
      layout.add(
         "clear",
         CustomButtonWidget.Companion
            .builder(TextureIds.INSTANCE.KEYBIND_CLEAR_LANG as Component, { it: CustomButtonWidget ->
               `$keybindWidget`.compounding = false
               `$keybindWidget`.resetting = false
               `this$0`.accept(FzzyKeybindUnbound.INSTANCE)
            })
            .noMessage()
            .size(11, 10)
            .activeSupplier({ 
               !(`this$0`.get() == FzzyKeybindUnbound.INSTANCE)
            })
            .tooltip(TextureIds.INSTANCE.KEYBIND_CLEAR_LANG as Component)
            .textures(TextureIds.INSTANCE.KEYBIND_CLEAR, TextureIds.INSTANCE.KEYBIND_CLEAR_DISABLED, TextureIds.INSTANCE.KEYBIND_CLEAR_HIGHLIGHTED)
            .build() as LayoutElement,
         LayoutWidget.Position.Impl.RIGHT,
         LayoutWidget.Position.Impl.ALIGN_RIGHT,
         LayoutWidget.Position.Impl.HORIZONTAL_TO_TOP_EDGE
      )
      layout.add(
         "compound",
         CustomButtonWidget.Companion
            .builder(TextureIds.INSTANCE.KEYBIND_ADD_LANG as Component, { it: CustomButtonWidget ->
               `$keybindWidget`.compounding = true
               `$keybindWidget`.resetting = true
               `$keybindWidget`.justCLickedToggle = true
               `$keybindWidget`.setupHandler()
            })
            .noMessage()
            .size(11, 10)
            .activeSupplier({ 
               !(`this$0`.get() == FzzyKeybindUnbound.INSTANCE)
            })
            .tooltip(TextureIds.INSTANCE.KEYBIND_ADD_LANG as Component)
            .textures(TextureIds.INSTANCE.KEYBIND_ADD, TextureIds.INSTANCE.KEYBIND_ADD_DISABLED, TextureIds.INSTANCE.KEYBIND_ADD_HIGHLIGHTED)
            .build() as LayoutElement,
         LayoutWidget.Position.Impl.BELOW,
         LayoutWidget.Position.Impl.ALIGN_RIGHT,
         LayoutWidget.Position.Impl.VERTICAL_TO_LEFT_EDGE
      )
      return LayoutClickableWidget(0, 0, 110, 20, layout)
   }

   public open fun instanceEntry(): ValidatedKeybind {
      return ValidatedField.copyProvidersTo(this as ValidatedField<FzzyKeybind>, ValidatedKeybind(this.getStoredValue().clone()))
   }

   @Internal
   public override fun isValidEntry(input: Any?): Boolean {
      if (input == null) {
         return false
      } else {
         var var2: Boolean
         try {
            var2 = FzzyKeybind.class.isAssignableFrom(input.getClass())
               && this.validateEntry(input as FzzyKeybind, EntryValidator.ValidationType.STRONG).isValid()
            } catch (var4: java.lang.Throwable) {
            var2 = false
         }

         return var2
      }
   }

   public open fun copyValue(input: FzzyKeybind): FzzyKeybind {
      return input.clone()
   }

   public override fun relevant(inputCode: Int, ctrl: Boolean, shift: Boolean, alt: Boolean): Boolean {
      return this.getStoredValue().relevant(inputCode, ctrl, shift, alt)
   }

   public override fun isPressed(): Boolean {
      return this.getStoredValue().isPressed()
   }

   public override fun needsCtrl(): Boolean {
      return this.getStoredValue().needsCtrl()
   }

   public override fun needsShift(): Boolean {
      return this.getStoredValue().needsShift()
   }

   public override fun needsAlt(): Boolean {
      return this.getStoredValue().needsAlt()
   }

   public override fun toString(): String {
      return "Validated Keybind[value=${this.getStoredValue()}]"
   }

   public companion object {
      private final var key2int: SoftReference<Map<String, Int>>
      private final var int2key: SoftReference<Map<Int, String>>

      private fun serialize(int: Int): TomlElement {
         var int2key: java.util.Map = ValidatedKeybind.int2key.get()
         if (int2key == null || int2key.isEmpty()) {
            int2key = this.initInt2Key()
         }

         val var4: java.lang.String = int2key.get(var1) as java.lang.String
         return if (var4 == null) TomlElementKt.TomlLiteral(var1) as TomlElement else TomlElementKt.TomlLiteral(var4) as TomlElement
      }

      private fun deserializeKey(element: TomlElement): ValidationResult<Int> {
         var key2Int: java.util.Map = ValidatedKeybind.key2int.get()
         if (key2Int == null || key2Int.isEmpty()) {
            key2Int = this.initKey2Int()
         }

         if (element !is TomlLiteral) {
            return ValidationResult.Companion.error$default(
               ValidationResult.Companion, -1, ValidationResult.Errors.INSTANCE.DESERIALIZATION, "Keybind toml element not a TomlLiteral", null, 8, null
            )
         } else {
            var var7: ValidationResult
            when (ValidatedKeybind.Companion.WhenMappings.$EnumSwitchMapping$0[(element as TomlLiteral).getType().ordinal()]) {
               1 -> {
                  val var8: java.lang.String = (element as TomlLiteral).toString().toLowerCase(Locale.ROOT)
                  val var9: Int = key2Int.get(var8) as Int
                  val var5: Int = var9 ?: -1
                  var7 = ValidationResult.Companion
                     .predicated(var5, var5 != -1, ValidationResult.Errors.INSTANCE.INVALID, { b: ValidationResult.ErrorEntry.Builder ->
                        b.content("String key [$`$key`] not valid")
                     })
                  }
               2 -> {
                  val var10000: Int = TomlElementKt.toIntOrNull(element as TomlLiteral)
                  val var4: Int = var10000 ?: -1
                  var7 = ValidationResult.Companion
                     .predicated(var4, var4 != -1, ValidationResult.Errors.INSTANCE.INVALID, { b: ValidationResult.ErrorEntry.Builder ->
                        b.content("Int key [$`$element`] not valid")
                     })
                  }
               else -> return ValidationResult.Companion.error$default(
                     ValidationResult.Companion, -1, ValidationResult.Errors.INSTANCE.INVALID, "Keybind element invalid", null, 8, null
                  )
            }

            return var7
         }
      }

      private fun deserializeKeyTyped(element: TomlElement): ValidationResult<Pair<ContextInput, Int>> {
         var key2Int: java.util.Map = ValidatedKeybind.key2int.get()
         if (key2Int == null || key2Int.isEmpty()) {
            key2Int = this.initKey2Int()
         }

         if (element !is TomlLiteral) {
            return ValidationResult.Companion.error$default(
               ValidationResult.Companion,
               Pair(ContextInput.KEYBOARD, -1),
               ValidationResult.Errors.INSTANCE.DESERIALIZATION,
               "Keybind toml element not a TomlLiteral",
               null,
               8,
               null
            )
         } else {
            var var9: ValidationResult
            when (ValidatedKeybind.Companion.WhenMappings.$EnumSwitchMapping$0[(element as TomlLiteral).getType().ordinal()]) {
               1 -> {
                  val var10: java.lang.String = (element as TomlLiteral).toString().toLowerCase(Locale.ROOT)
                  val var11: Int = key2Int.get(var10) as Int
                  val var8: Int = var11 ?: -1
                  var9 = ValidationResult.Companion
                     .predicated(
                        Pair(if (0 <= var8 && var8 < 8) ContextInput.MOUSE else ContextInput.KEYBOARD, var8),
                        var8 != -1,
                        ValidationResult.Errors.INSTANCE.INVALID,
                        { b: ValidationResult.ErrorEntry.Builder ->
                           b.content("String key [$`$key`] not valid")
                        }
                     )
                  }
               2 -> {
                  val var10000: Int = TomlElementKt.toIntOrNull(element as TomlLiteral)
                  val var4: Int = var10000 ?: -1
                  var9 = ValidationResult.Companion
                     .predicated(
                        Pair(if (0 <= var4 && var4 < 8) ContextInput.MOUSE else ContextInput.KEYBOARD, var4),
                        var4 != -1,
                        ValidationResult.Errors.INSTANCE.INVALID,
                        { b: ValidationResult.ErrorEntry.Builder ->
                           b.content("Int key [$`$element`] not valid")
                        }
                     )
                  }
               else -> return ValidationResult.Companion.error$default(
                     ValidationResult.Companion,
                     Pair(ContextInput.KEYBOARD, -1),
                     ValidationResult.Errors.INSTANCE.INVALID,
                     "Keybind element invalid",
                     null,
                     8,
                     null
                  )
            }

            return var9
         }
      }

      private fun initInt2Key(): Map<Int, String> {
         val m: java.util.Map = MapsKt.mapOf(
            arrayOf(
               TuplesKt.to(0, "mouse.left"),
               TuplesKt.to(1, "mouse.right"),
               TuplesKt.to(2, "mouse.middle"),
               TuplesKt.to(3, "mouse.4"),
               TuplesKt.to(4, "mouse.5"),
               TuplesKt.to(5, "mouse.6"),
               TuplesKt.to(6, "mouse.7"),
               TuplesKt.to(7, "mouse.8"),
               TuplesKt.to(48, "0"),
               TuplesKt.to(49, "1"),
               TuplesKt.to(50, "2"),
               TuplesKt.to(51, "3"),
               TuplesKt.to(52, "4"),
               TuplesKt.to(53, "5"),
               TuplesKt.to(54, "6"),
               TuplesKt.to(55, "7"),
               TuplesKt.to(56, "8"),
               TuplesKt.to(57, "9"),
               TuplesKt.to(65, "a"),
               TuplesKt.to(66, "b"),
               TuplesKt.to(67, "c"),
               TuplesKt.to(68, "d"),
               TuplesKt.to(69, "e"),
               TuplesKt.to(70, "f"),
               TuplesKt.to(71, "g"),
               TuplesKt.to(72, "h"),
               TuplesKt.to(73, "i"),
               TuplesKt.to(74, "j"),
               TuplesKt.to(75, "k"),
               TuplesKt.to(76, "l"),
               TuplesKt.to(77, "m"),
               TuplesKt.to(78, "n"),
               TuplesKt.to(79, "o"),
               TuplesKt.to(80, "p"),
               TuplesKt.to(81, "q"),
               TuplesKt.to(82, "r"),
               TuplesKt.to(83, "s"),
               TuplesKt.to(84, "t"),
               TuplesKt.to(85, "u"),
               TuplesKt.to(86, "v"),
               TuplesKt.to(87, "w"),
               TuplesKt.to(88, "x"),
               TuplesKt.to(89, "y"),
               TuplesKt.to(90, "z"),
               TuplesKt.to(290, "f1"),
               TuplesKt.to(291, "f2"),
               TuplesKt.to(292, "f3"),
               TuplesKt.to(293, "f4"),
               TuplesKt.to(294, "f5"),
               TuplesKt.to(295, "f6"),
               TuplesKt.to(296, "f7"),
               TuplesKt.to(297, "f8"),
               TuplesKt.to(298, "f9"),
               TuplesKt.to(299, "f10"),
               TuplesKt.to(300, "f11"),
               TuplesKt.to(301, "f12"),
               TuplesKt.to(302, "f13"),
               TuplesKt.to(303, "f14"),
               TuplesKt.to(304, "f15"),
               TuplesKt.to(305, "f16"),
               TuplesKt.to(306, "f17"),
               TuplesKt.to(307, "f18"),
               TuplesKt.to(308, "f19"),
               TuplesKt.to(309, "f20"),
               TuplesKt.to(310, "f21"),
               TuplesKt.to(311, "f22"),
               TuplesKt.to(312, "f23"),
               TuplesKt.to(313, "f24"),
               TuplesKt.to(314, "f25"),
               TuplesKt.to(282, "num.lock"),
               TuplesKt.to(320, "keypad.0"),
               TuplesKt.to(321, "keypad.1"),
               TuplesKt.to(322, "keypad.2"),
               TuplesKt.to(323, "keypad.3"),
               TuplesKt.to(324, "keypad.4"),
               TuplesKt.to(325, "keypad.5"),
               TuplesKt.to(326, "keypad.6"),
               TuplesKt.to(327, "keypad.7"),
               TuplesKt.to(328, "keypad.8"),
               TuplesKt.to(329, "keypad.9"),
               TuplesKt.to(334, "keypad.add"),
               TuplesKt.to(330, "keypad.decimal"),
               TuplesKt.to(335, "keypad.enter"),
               TuplesKt.to(336, "keypad.equal"),
               TuplesKt.to(332, "keypad.multiply"),
               TuplesKt.to(331, "keypad.divide"),
               TuplesKt.to(333, "keypad.subtract"),
               TuplesKt.to(264, "down"),
               TuplesKt.to(263, "left"),
               TuplesKt.to(262, "right"),
               TuplesKt.to(265, "up"),
               TuplesKt.to(39, "apostrophe"),
               TuplesKt.to(92, "backslash"),
               TuplesKt.to(44, "comma"),
               TuplesKt.to(61, "equal"),
               TuplesKt.to(96, "grave.accent"),
               TuplesKt.to(91, "left.bracket"),
               TuplesKt.to(45, "minus"),
               TuplesKt.to(46, "period"),
               TuplesKt.to(93, "right.bracket"),
               TuplesKt.to(59, "semicolon"),
               TuplesKt.to(47, "slash"),
               TuplesKt.to(32, "space"),
               TuplesKt.to(258, "tab"),
               TuplesKt.to(342, "left.alt"),
               TuplesKt.to(341, "left.control"),
               TuplesKt.to(340, "left.shift"),
               TuplesKt.to(343, "left.win"),
               TuplesKt.to(346, "right.alt"),
               TuplesKt.to(345, "right.control"),
               TuplesKt.to(344, "right.shift"),
               TuplesKt.to(347, "right.win"),
               TuplesKt.to(257, "enter"),
               TuplesKt.to(256, "escape"),
               TuplesKt.to(259, "backspace"),
               TuplesKt.to(261, "delete"),
               TuplesKt.to(269, "end"),
               TuplesKt.to(268, "home"),
               TuplesKt.to(260, "insert"),
               TuplesKt.to(267, "page.down"),
               TuplesKt.to(266, "page.up"),
               TuplesKt.to(280, "caps.lock"),
               TuplesKt.to(284, "pause"),
               TuplesKt.to(281, "scroll.lock"),
               TuplesKt.to(348, "menu"),
               TuplesKt.to(283, "print.screen"),
               TuplesKt.to(161, "world.1"),
               TuplesKt.to(162, "world.2")
            )
         )
         ValidatedKeybind.int2key = SoftReference<>(m)
         return m
      }

      private fun initKey2Int(): Map<String, Int> {
         val m: java.util.Map = MapsKt.mapOf(
            arrayOf(
               TuplesKt.to("mouse.left", 0),
               TuplesKt.to("mouse.right", 1),
               TuplesKt.to("mouse.middle", 2),
               TuplesKt.to("mouse.4", 3),
               TuplesKt.to("mouse.5", 4),
               TuplesKt.to("mouse.6", 5),
               TuplesKt.to("mouse.7", 6),
               TuplesKt.to("mouse.8", 7),
               TuplesKt.to("0", 48),
               TuplesKt.to("1", 49),
               TuplesKt.to("2", 50),
               TuplesKt.to("3", 51),
               TuplesKt.to("4", 52),
               TuplesKt.to("5", 53),
               TuplesKt.to("6", 54),
               TuplesKt.to("7", 55),
               TuplesKt.to("8", 56),
               TuplesKt.to("9", 57),
               TuplesKt.to("a", 65),
               TuplesKt.to("b", 66),
               TuplesKt.to("c", 67),
               TuplesKt.to("d", 68),
               TuplesKt.to("e", 69),
               TuplesKt.to("f", 70),
               TuplesKt.to("g", 71),
               TuplesKt.to("h", 72),
               TuplesKt.to("i", 73),
               TuplesKt.to("j", 74),
               TuplesKt.to("k", 75),
               TuplesKt.to("l", 76),
               TuplesKt.to("m", 77),
               TuplesKt.to("n", 78),
               TuplesKt.to("o", 79),
               TuplesKt.to("p", 80),
               TuplesKt.to("q", 81),
               TuplesKt.to("r", 82),
               TuplesKt.to("s", 83),
               TuplesKt.to("t", 84),
               TuplesKt.to("u", 85),
               TuplesKt.to("v", 86),
               TuplesKt.to("w", 87),
               TuplesKt.to("x", 88),
               TuplesKt.to("y", 89),
               TuplesKt.to("z", 90),
               TuplesKt.to("f1", 290),
               TuplesKt.to("f2", 291),
               TuplesKt.to("f3", 292),
               TuplesKt.to("f4", 293),
               TuplesKt.to("f5", 294),
               TuplesKt.to("f6", 295),
               TuplesKt.to("f7", 296),
               TuplesKt.to("f8", 297),
               TuplesKt.to("f9", 298),
               TuplesKt.to("f10", 299),
               TuplesKt.to("f11", 300),
               TuplesKt.to("f12", 301),
               TuplesKt.to("f13", 302),
               TuplesKt.to("f14", 303),
               TuplesKt.to("f15", 304),
               TuplesKt.to("f16", 305),
               TuplesKt.to("f17", 306),
               TuplesKt.to("f18", 307),
               TuplesKt.to("f19", 308),
               TuplesKt.to("f20", 309),
               TuplesKt.to("f21", 310),
               TuplesKt.to("f22", 311),
               TuplesKt.to("f23", 312),
               TuplesKt.to("f24", 313),
               TuplesKt.to("f25", 314),
               TuplesKt.to("num.lock", 282),
               TuplesKt.to("keypad.0", 320),
               TuplesKt.to("keypad.1", 321),
               TuplesKt.to("keypad.2", 322),
               TuplesKt.to("keypad.3", 323),
               TuplesKt.to("keypad.4", 324),
               TuplesKt.to("keypad.5", 325),
               TuplesKt.to("keypad.6", 326),
               TuplesKt.to("keypad.7", 327),
               TuplesKt.to("keypad.8", 328),
               TuplesKt.to("keypad.9", 329),
               TuplesKt.to("keypad.add", 334),
               TuplesKt.to("keypad.decimal", 330),
               TuplesKt.to("keypad.enter", 335),
               TuplesKt.to("keypad.equal", 336),
               TuplesKt.to("keypad.multiply", 332),
               TuplesKt.to("keypad.divide", 331),
               TuplesKt.to("keypad.subtract", 333),
               TuplesKt.to("down", 264),
               TuplesKt.to("left", 263),
               TuplesKt.to("right", 262),
               TuplesKt.to("up", 265),
               TuplesKt.to("apostrophe", 39),
               TuplesKt.to("backslash", 92),
               TuplesKt.to("comma", 44),
               TuplesKt.to("equal", 61),
               TuplesKt.to("grave.accent", 96),
               TuplesKt.to("left.bracket", 91),
               TuplesKt.to("minus", 45),
               TuplesKt.to("period", 46),
               TuplesKt.to("right.bracket", 93),
               TuplesKt.to("semicolon", 59),
               TuplesKt.to("slash", 47),
               TuplesKt.to("space", 32),
               TuplesKt.to("tab", 258),
               TuplesKt.to("alt", 342),
               TuplesKt.to("control", 341),
               TuplesKt.to("ctrl", 341),
               TuplesKt.to("shift", 340),
               TuplesKt.to("left.alt", 342),
               TuplesKt.to("left.control", 341),
               TuplesKt.to("left.shift", 340),
               TuplesKt.to("left.win", 343),
               TuplesKt.to("right.alt", 346),
               TuplesKt.to("right.control", 345),
               TuplesKt.to("right.shift", 344),
               TuplesKt.to("right.win", 347),
               TuplesKt.to("enter", 257),
               TuplesKt.to("escape", 256),
               TuplesKt.to("backspace", 259),
               TuplesKt.to("delete", 261),
               TuplesKt.to("end", 269),
               TuplesKt.to("home", 268),
               TuplesKt.to("insert", 260),
               TuplesKt.to("page.down", 267),
               TuplesKt.to("page.up", 266),
               TuplesKt.to("caps.lock", 280),
               TuplesKt.to("pause", 284),
               TuplesKt.to("scroll.lock", 281),
               TuplesKt.to("menu", 348),
               TuplesKt.to("print.screen", 283),
               TuplesKt.to("world.1", 161),
               TuplesKt.to("world.2", 162)
            )
         )
         ValidatedKeybind.key2int = SoftReference<>(m)
         return m
      }
   }

   @SourceDebugExtension(["SMAP\nValidatedKeybind.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ValidatedKeybind.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$KeybindWidget\n+ 2 fzzy_config.kt\nme/fzzyhmstrs/fzzy_config/Fzzy_configKt\n*L\n1#1,748:1\n31#2:749\n31#2:750\n31#2:751\n*S KotlinDebug\n*F\n+ 1 ValidatedKeybind.kt\nme/fzzyhmstrs/fzzy_config/validation/misc/ValidatedKeybind$KeybindWidget\n*L\n356#1:749\n371#1:750\n394#1:751\n*E\n"])
   private inner class KeybindWidget : CustomPressableWidget(0, 0, 99, 20, ValidatedKeybind.this.get().keybind() as Component) {
      protected open val textures: TextureProvider =
         TextureSet(
            Fzzy_configKt.simpleId("widget/text_field"), Fzzy_configKt.simpleId("widget/text_field"), Fzzy_configKt.simpleId("widget/text_field_highlighted")
         ) as TextureProvider

      public final var resetting: Boolean
         internal set

      public final var compounding: Boolean
         internal set

      public final var justCLickedToggle: Boolean
         internal set

      public final var justClickedShift: Boolean
         internal set

      public open fun getMessage(): Component {
         val var6: Component
         if (this.resetting) {
            val var4: MutableComponent
            if (this.compounding) {
               val var10000: FcText = FcText.INSTANCE
               val var1: Array<Any> = arrayOf(ValidatedKeybind.this.get().keybind(), null)
               val var10004: FcText = FcText.INSTANCE
               val var2: Array<Any> = arrayOfNulls(1)
               val var10008: MutableComponent = FcText.INSTANCE.literal("  ").withStyle(ChatFormatting.UNDERLINE)
               var2[0] = var10008
               var1[1] = var10004.translatable("fc.keybind.resetting", var2)
               var4 = var10000.translatable("fc.keybind.or", var1)
            } else {
               val var5: FcText = FcText.INSTANCE
               val var3: Array<Any> = arrayOfNulls(1)
               val var7: MutableComponent = ValidatedKeybind.this.get().keybind().copy().withStyle(ChatFormatting.UNDERLINE)
               var3[0] = var7
               var4 = var5.translatable("fc.keybind.resetting", var3)
            }

            var6 = var4 as Component
         } else {
            var6 = ValidatedKeybind.this.get().keybind() as Component
         }

         return var6
      }

      public open fun setFocused(focused: Boolean) {
         super.setFocused(focused)
         if (!focused) {
            if (this.resetting && !this.compounding) {
               ValidatedKeybind.this.accept(FzzyKeybindUnbound.INSTANCE)
            }

            this.resetting = false
            this.compounding = false
            var var10000: Any = Minecraft.getInstance().gui.screen()
            if (var10000 != null) {
               var10000 = var10000
               if (var10000 !is ConfigScreen) {
                  var10000 = null
               }

               var10000 = var10000 as ConfigScreen
               if (var10000 as ConfigScreen != null) {
                  ((ConfigScreen)var10000).setGlobalInputHandler(null)
               }
            }
         }
      }

      public override fun onPress() {
         this.resetting = true
         this.justCLickedToggle = true
         if (PortingUtils.INSTANCE.isShiftDown() && !(ValidatedKeybind.access$getStoredValue(ValidatedKeybind.this) == FzzyKeybindUnbound.INSTANCE)) {
            this.justClickedShift = true
            this.compounding = true
         }

         this.setupHandler()
      }

      public fun setupHandler() {
         var var10000: Any = Minecraft.getInstance().gui.screen()
         if (var10000 != null) {
            var10000 = var10000
            if (var10000 !is ConfigScreen) {
               var10000 = null
            }

            var10000 = var10000 as ConfigScreen
            if (var10000 as ConfigScreen != null) {
               ((ConfigScreen)var10000).setGlobalInputHandler(
                  lambda_0@{ key: Int, released: Boolean, type: ContextInput, ctrl: Boolean, shift: Boolean, alt: Boolean ->
                     if (released && !`this$0`.justCLickedToggle && !`this$0`.justClickedShift) {
                        if (key == 256 && !ctrl && !shift && !alt) {
                           if (!`this$0`.compounding) {
                              `this$1`.accept(FzzyKeybindUnbound.INSTANCE)
                           }
                        } else if (`this$0`.compounding) {
                           `this$1`.accept(`this$1`.get().compoundWith(FzzyKeybindSimple(key, type, ctrl, shift, alt)))
                        } else {
                           `this$1`.accept(FzzyKeybindSimple(key, type, ctrl, shift, alt))
                        }

                        `this$0`.resetting = false
                        `this$0`.compounding = false
                        var var10000: Any = Minecraft.getInstance().gui.screen()
                        if (var10000 != null) {
                           var10000 = var10000
                           if (var10000 !is ConfigScreen) {
                              var10000 = null
                           }

                           var10000 = var10000 as ConfigScreen
                           if (var10000 as ConfigScreen != null) {
                              ((ConfigScreen)var10000).setGlobalInputHandler(null)
                           }
                        }

                        return@lambda_0 TriState.TRUE
                     } else {
                        if (released && (key == 340 || key == 344)) {
                           `this$0`.justClickedShift = false
                        }

                        if (released && (key == 0 || key == 257 || key == 32 || key == 335)) {
                           `this$0`.justCLickedToggle = false
                        }

                        return@lambda_0 TriState.FALSE
                     }
                  }
               )
            }
         }
      }

      protected open fun createNarrationMessage(): MutableComponent {
         val var3: MutableComponent
         if (this.resetting) {
            val var10000: FcText = FcText.INSTANCE
            val var1: Array<Any> = arrayOfNulls(1)
            val var10004: Component = this.message
            var1[0] = var10004
            var3 = var10000.translatable("fc.keybind.resetting.narrate", var1)
         } else {
            val var4: FcText = FcText.INSTANCE
            val var2: Array<Any> = arrayOfNulls(1)
            val var5: Component = this.message
            var2[0] = var5
            var3 = var4.translatable("fc.keybind.narrate", var2)
         }

         return var3
      }
   }
}
