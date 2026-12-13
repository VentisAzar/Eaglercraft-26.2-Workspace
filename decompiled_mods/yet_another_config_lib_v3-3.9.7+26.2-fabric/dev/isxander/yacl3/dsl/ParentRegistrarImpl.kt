package dev.isxander.yacl3.dsl

import java.util.concurrent.CompletableFuture
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

@SourceDebugExtension(["SMAP\nImpl.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Impl.kt\ndev/isxander/yacl3/dsl/ParentRegistrarImpl\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,310:1\n1#2:311\n*E\n"])
public class ParentRegistrarImpl<T, DSL extends Buildable<T>, INNER>(adder: (Any, String) -> Unit,
      dslFactory: (String) -> Any,
      getter: (String) -> CompletableFuture<Any>,
      innerGetter: (String) -> CompletableFuture<Any>
   ) :
   ParentRegistrar<T, DSL, INNER> {
   private final val adder: (Any, String) -> Unit
   private final val dslFactory: (String) -> Any
   private final val getter: (String) -> CompletableFuture<Any>
   private final val innerGetter: (String) -> CompletableFuture<Any>

   init {
      this.adder = adder
      this.dslFactory = dslFactory
      this.getter = getter
      this.innerGetter = innerGetter
   }

   public override fun register(id: String, registrant: Any): Any {
      this.adder(registrant, id)
      return (T)registrant
   }

   public override fun register(id: String, block: (Any) -> Unit): Any {
      val var3: Any = this.dslFactory(id)
      block(var3)
      return this.register(id, (T)(var3 as Buildable).build())
   }

   public override fun registering(id: String?, block: (Any) -> Unit): RegisterableActionDelegateProvider<Any, Any> {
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
      // 00: aload 2
      // 01: ldc "block"
      // 03: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 06: new dev/isxander/yacl3/dsl/RegisterableActionDelegateProvider
      // 09: dup
      // 0a: new dev/isxander/yacl3/dsl/ParentRegistrarImpl$registering$1
      // 0d: dup
      // 0e: aload 0
      // 0f: invokespecial dev/isxander/yacl3/dsl/ParentRegistrarImpl$registering$1.<init> (Ljava/lang/Object;)V
      // 12: checkcast kotlin/jvm/functions/Function2
      // 15: aload 2
      // 16: aload 1
      // 17: invokespecial dev/isxander/yacl3/dsl/RegisterableActionDelegateProvider.<init> (Lkotlin/jvm/functions/Function2;Lkotlin/jvm/functions/Function1;Ljava/lang/String;)V
      // 1a: areturn
   }

   public override fun futureRef(id: String): CompletableFuture<Any> {
      return this.getter(id) as CompletableFuture<T>
   }

   public open val futureRef: ReadOnlyProperty<Any?, CompletableFuture<Any>>
      public open get() {
         return { var1: Any, property: KProperty ->
            `this$0`.futureRef(property.getName())
         }
      }


   public override fun ref(id: String): Any? {
      return this.futureRef(id).getNow(null)
   }

   public open val ref: ReadOnlyProperty<Any?, Any?>
      public open get() {
         return { var1: Any, property: KProperty ->
            `this$0`.ref(property.getName())
         }
      }


   public override operator fun get(id: String): CompletableFuture<Any> {
      return this.innerGetter(id) as CompletableFuture<INNER>
   }
}
