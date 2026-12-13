package dev.isxander.yacl3.dsl

import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.YetAnotherConfigLib
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage

public fun <T> CompletableFuture<T>.onReady(block: (T) -> Unit): CompletableFuture<T> {
   return (CompletableFuture<T>)`$this$onReady`.whenComplete({ p0: Any, p1: Any ->
      `$tmp0`(p0, p1)
   })
}

public operator fun <T> CompletableFuture<out ParentRegistrar<*, *, T>>.get(id: String): CompletableFuture<T> {
   val var10000: CompletableFuture = `$this$get`.thenCompose({ p0: Any ->
      `$tmp0`(p0) as CompletionStage
   })
   return var10000
}

public fun <T> CompletableFuture<OptionRegistrar>.futureRef(id: String): CompletableFuture<Option<T>> {
   val var10000: CompletableFuture = `$this$futureRef`.thenCompose({ p0: Any ->
      `$tmp0`(p0) as CompletionStage
   })
   return var10000
}

public fun <T> CompletableFuture<OptionRegistrar>.futureRef(): RegisterableDelegateProvider<CompletableFuture<Option<T>>> {
   return RegisterableDelegateProvider<>({ it: java.lang.String ->
      futureRef(`$this_futureRef`, it)
   }, null)
}

public fun YetAnotherConfigLib(id: String, block: (RootDsl) -> Unit): YetAnotherConfigLib {
   val var2: RootDslImpl = RootDslImpl(id)
   block(var2)
   return var2.build()
}
