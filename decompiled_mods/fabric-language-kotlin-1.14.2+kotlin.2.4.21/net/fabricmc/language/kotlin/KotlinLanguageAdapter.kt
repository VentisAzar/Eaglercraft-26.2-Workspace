package net.fabricmc.language.kotlin

import net.fabricmc.loader.language.LanguageAdapter
import net.fabricmc.loader.language.LanguageAdapter.Options

public class KotlinLanguageAdapter : LanguageAdapter {
   public open fun createInstance(clazz: Class<*>, options: Options): Any {
      KotlinLanguageAdapterKt.access$getLogger$p()
         .warn("$clazz is using a deprecated language adapter, support for this will be dropped in a future update. Update $clazz.")
         var var10000: Any = JvmClassMappingKt.getKotlinClass(clazz).getObjectInstance()
      if (var10000 == null) {
         val `$this$createInstance_u24lambda_u240`: KotlinLanguageAdapter = this
         System.err.println("Unable to find Kotlin object instance for ${clazz.getName()}, constructing new instance")
         var10000 = clazz.newInstance()
      }

      return var10000
   }
}
