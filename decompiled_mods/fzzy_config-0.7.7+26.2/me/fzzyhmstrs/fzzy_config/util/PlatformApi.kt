package me.fzzyhmstrs.fzzy_config.util

import java.io.File
import java.util.Optional
import java.util.function.BiConsumer
import me.fzzyhmstrs.fzzy_config.util.platform.Platform
import me.fzzyhmstrs.fzzy_config.util.platform.Registrar
import me.fzzyhmstrs.fzzy_config.util.platform.RegistryBuilder
import net.minecraft.core.Registry
import org.slf4j.Logger

public interface PlatformApi {
   public abstract fun isClient(): Boolean {
   }

   public abstract fun configDir(): File {
   }

   public abstract fun gameDir(): File {
   }

   public abstract fun isModLoaded(mod: String): Boolean {
   }

   public abstract fun isDev(): Boolean {
   }

   public abstract fun devLogger(name: String): Logger {
   }

   public abstract fun <T : Any> createRegistrar(namespace: String, registry: Registry<T>): Registrar<T> {
   }

   public abstract fun <T> createRegistryBuilder(namespace: String): RegistryBuilder {
   }

   public abstract fun <T : Any> buildRegistryTranslations(obj: T, prefix: String, lang: String, logWarnings: Boolean, builder: BiConsumer<String, String>) {
   }

   public abstract fun testVersion(id: String, version: String): Optional<Int> {
   }

   public abstract fun platform(): Platform {
   }
}
