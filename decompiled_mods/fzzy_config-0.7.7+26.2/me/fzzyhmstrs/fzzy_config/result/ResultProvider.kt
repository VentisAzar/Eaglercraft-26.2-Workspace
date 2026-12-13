package me.fzzyhmstrs.fzzy_config.result

import me.fzzyhmstrs.fzzy_config.result.ResultArg.Processor

public interface ResultProvider<T> {
   public abstract fun getResult(scope: String): Any {
   }

   public open fun <R> getArgResult(scope: String, arg: ResultArg<in Any, out R>): R {
      val var10000: java.lang.String = ResultArg.Companion.getArgs(scope).get(arg.arg)
      return (R)(if (var10000 == null) arg.fallback else arg.applyArg(this.getResult(ResultArg.Companion.stripArgs(scope)), var10000))
   }

   public open fun processArgResults(scope: String, vararg arg: Processor) {
      val argMap: java.util.Map = ResultArg.Companion.getArgs(scope)
      val result: Any = this.getResult(ResultArg.Companion.stripArgs(scope))

      for (a in arg) {
         val var10000: java.lang.String = argMap.get(a.getArg$fzzy_config()) as java.lang.String
         if (var10000 != null) {
            a.applyArg((java.lang.String)result, var10000)
         }
      }
   }
}
