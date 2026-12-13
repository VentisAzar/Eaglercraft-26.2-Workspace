package dev.isxander.zoomify.zoom

import dev.isxander.zoomify.config.ZoomifySettings

public fun RegularZoomHelper(settings: ZoomifySettings): ZoomHelper {
   // $VF: Couldn't be decompiled
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
   //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
   //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
   //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
   //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
   //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
   //
   // Bytecode:
   // 00: aload 0
   // 01: ldc "settings"
   // 03: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
   // 06: new dev/isxander/zoomify/zoom/ZoomHelper
   // 09: dup
   // 0a: new dev/isxander/zoomify/zoom/TransitionInterpolator
   // 0d: dup
   // 0e: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$1
   // 11: dup
   // 12: aload 0
   // 13: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getZoomInTransition ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 16: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$1.<init> (Ljava/lang/Object;)V
   // 19: checkcast kotlin/jvm/functions/Function0
   // 1c: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$2
   // 1f: dup
   // 20: aload 0
   // 21: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getZoomOutTransition ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 24: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$2.<init> (Ljava/lang/Object;)V
   // 27: checkcast kotlin/jvm/functions/Function0
   // 2a: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$3
   // 2d: dup
   // 2e: aload 0
   // 2f: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getZoomInTime ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 32: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$3.<init> (Ljava/lang/Object;)V
   // 35: checkcast kotlin/jvm/functions/Function0
   // 38: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$4
   // 3b: dup
   // 3c: aload 0
   // 3d: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getZoomOutTime ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 40: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$4.<init> (Ljava/lang/Object;)V
   // 43: checkcast kotlin/jvm/functions/Function0
   // 46: invokespecial dev/isxander/zoomify/zoom/TransitionInterpolator.<init> (Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)V
   // 49: checkcast dev/isxander/zoomify/zoom/Interpolator
   // 4c: new dev/isxander/zoomify/zoom/SmoothInterpolator
   // 4f: dup
   // 50: aload 0
   // 51: invokedynamic invoke (Ldev/isxander/zoomify/config/ZoomifySettings;)Lkotlin/jvm/functions/Function0; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()Ljava/lang/Object;, dev/isxander/zoomify/zoom/DefaultZoomHelpersKt.RegularZoomHelper$lambda$0 (Ldev/isxander/zoomify/config/ZoomifySettings;)D, ()Ljava/lang/Double; ]
   // 56: invokespecial dev/isxander/zoomify/zoom/SmoothInterpolator.<init> (Lkotlin/jvm/functions/Function0;)V
   // 59: checkcast dev/isxander/zoomify/zoom/Interpolator
   // 5c: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$6
   // 5f: dup
   // 60: aload 0
   // 61: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getInitialZoom ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 64: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$6.<init> (Ljava/lang/Object;)V
   // 67: checkcast kotlin/jvm/functions/Function0
   // 6a: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$7
   // 6d: dup
   // 6e: aload 0
   // 6f: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getZoomPerStep ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 72: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$7.<init> (Ljava/lang/Object;)V
   // 75: checkcast kotlin/jvm/functions/Function0
   // 78: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$8
   // 7b: dup
   // 7c: aload 0
   // 7d: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getScrollStepCount ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 80: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$RegularZoomHelper$8.<init> (Ljava/lang/Object;)V
   // 83: checkcast kotlin/jvm/functions/Function0
   // 86: invokespecial dev/isxander/zoomify/zoom/ZoomHelper.<init> (Ldev/isxander/zoomify/zoom/Interpolator;Ldev/isxander/zoomify/zoom/Interpolator;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)V
   // 89: areturn
}

public fun SecondaryZoomHelper(settings: ZoomifySettings): ZoomHelper {
   // $VF: Couldn't be decompiled
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
   //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
   //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
   //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
   //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
   //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
   //
   // Bytecode:
   // 00: aload 0
   // 01: ldc "settings"
   // 03: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
   // 06: new dev/isxander/zoomify/zoom/ZoomHelper
   // 09: dup
   // 0a: new dev/isxander/zoomify/zoom/TimedInterpolator
   // 0d: dup
   // 0e: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$SecondaryZoomHelper$1
   // 11: dup
   // 12: aload 0
   // 13: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getSecondaryZoomInTime ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 16: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$SecondaryZoomHelper$1.<init> (Ljava/lang/Object;)V
   // 19: checkcast kotlin/jvm/functions/Function0
   // 1c: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$SecondaryZoomHelper$2
   // 1f: dup
   // 20: aload 0
   // 21: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getSecondaryZoomOutTime ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 24: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$SecondaryZoomHelper$2.<init> (Ljava/lang/Object;)V
   // 27: checkcast kotlin/jvm/functions/Function0
   // 2a: invokespecial dev/isxander/zoomify/zoom/TimedInterpolator.<init> (Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)V
   // 2d: checkcast dev/isxander/zoomify/zoom/Interpolator
   // 30: getstatic dev/isxander/zoomify/zoom/InstantInterpolator.INSTANCE Ldev/isxander/zoomify/zoom/InstantInterpolator;
   // 33: checkcast dev/isxander/zoomify/zoom/Interpolator
   // 36: new dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$SecondaryZoomHelper$3
   // 39: dup
   // 3a: aload 0
   // 3b: invokevirtual dev/isxander/zoomify/config/ZoomifySettings.getSecondaryZoomAmount ()Ldev/isxander/yacl3/config/v3/ConfigEntry;
   // 3e: invokespecial dev/isxander/zoomify/zoom/DefaultZoomHelpersKt$SecondaryZoomHelper$3.<init> (Ljava/lang/Object;)V
   // 41: checkcast kotlin/jvm/functions/Function0
   // 44: invokedynamic invoke ()Lkotlin/jvm/functions/Function0; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()Ljava/lang/Object;, dev/isxander/zoomify/zoom/DefaultZoomHelpersKt.SecondaryZoomHelper$lambda$0 ()I, ()Ljava/lang/Integer; ]
   // 49: invokedynamic invoke ()Lkotlin/jvm/functions/Function0; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()Ljava/lang/Object;, dev/isxander/zoomify/zoom/DefaultZoomHelpersKt.SecondaryZoomHelper$lambda$1 ()I, ()Ljava/lang/Integer; ]
   // 4e: invokespecial dev/isxander/zoomify/zoom/ZoomHelper.<init> (Ldev/isxander/zoomify/zoom/Interpolator;Ldev/isxander/zoomify/zoom/Interpolator;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)V
   // 51: areturn
}
