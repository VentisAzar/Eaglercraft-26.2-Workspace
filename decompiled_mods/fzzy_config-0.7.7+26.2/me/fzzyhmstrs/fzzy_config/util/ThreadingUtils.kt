package me.fzzyhmstrs.fzzy_config.util

import java.io.File
import java.nio.file.FileSystems
import java.nio.file.Path
import java.nio.file.StandardWatchEventKinds
import java.nio.file.WatchService
import java.util.HashMap
import java.util.LinkedHashSet
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.config.ConfigEntry
import me.fzzyhmstrs.fzzy_config.impl.ConfigApiImpl.PermissionChecker
import net.peanuuutz.tomlkt.TomlTable

internal object ThreadingUtils {
   internal final val EXECUTOR: ExecutorService = Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("Fzzy Config Worker").factory())
   private final var FILE_WATCHER: ScheduledExecutorService?
   private final val watcherLock: ReentrantLock = ReentrantLock()
   private final val updatesLock: ReentrantLock = ReentrantLock()
   private final val watchService: WatchService = FileSystems.getDefault().newWatchService()
   private final val configWatchers: HashMap<Path, ConfigEntry<out Config>> = HashMap()
   private final val internalUpdates: MutableSet<Path> = LinkedHashSet() as java.util.Set

   public fun start(
      flags: Byte,
      executor: Executor,
      applier: (ConfigEntry<*>, ValidationResult<TomlTable>) -> Unit,
      updater: () -> Unit,
      permissionCheck: PermissionChecker
   ) {
      val watcher: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor(Thread.ofVirtual().name("Fzzy Config File Watcher").factory())
      watcher.scheduleAtFixedRate(
         { 
            // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
            // java.lang.NullPointerException: Cannot invoke "java.util.List.stream()" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.stats.Statement.getExprents()" is null
            //   at org.vineflower.kotlin.expr.KNewExprent.lambda$toJava$0(KNewExprent.java:128)
            //   at java.base/java.util.stream.ReferencePipeline$7$1FlatMap.accept(ReferencePipeline.java:288)
            //   at java.base/java.util.ArrayList$ArrayListSpliterator.forEachRemaining(ArrayList.java:1716)
            //   at java.base/java.util.stream.AbstractPipeline.copyInto(AbstractPipeline.java:570)
            //   at java.base/java.util.stream.AbstractPipeline.wrapAndCopyInto(AbstractPipeline.java:560)
            //   at java.base/java.util.stream.AbstractPipeline.evaluate(AbstractPipeline.java:635)
            //   at java.base/java.util.stream.AbstractPipeline.evaluateToArrayNode(AbstractPipeline.java:291)
            //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:652)
            //   at java.base/java.util.stream.ReferencePipeline.toArray(ReferencePipeline.java:658)
            //   at java.base/java.util.stream.ReferencePipeline.toList(ReferencePipeline.java:663)
            //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:131)
            //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.getCastedExprent(ExprProcessor.java:1054)
            //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.appendParamList(InvocationExprent.java:1151)
            //   at org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.toJava(InvocationExprent.java:921)
         },
         0L,
         503L,
         TimeUnit.MILLISECONDS
      )
      FILE_WATCHER = watcher
   }

   public fun stop() {
      watchService.close()
      if (FILE_WATCHER != null) {
         FILE_WATCHER.shutdown()
      }
   }

   public fun register(entry: ConfigEntry<out Config>) {
      try {
         watcherLock.lock()
         val file: File = entry.config.getDir()
         file.toPath().register(watchService, StandardWatchEventKinds.ENTRY_MODIFY)
         val var10000: ConfigEntry = configWatchers.compute(
            File(file, FcText.INSTANCE.concat(entry.config.name, entry.config.fileType().suffix())).toPath(), { p0: Any, p1: Any ->
               `$tmp0`(p0, p1) as ConfigEntry
            }
         )
      } finally {
         watcherLock.unlock()
      }
   }

   public fun update(file: File) {
      try {
         updatesLock.lock()
         val var10000: java.util.Set = internalUpdates
         val var10001: Path = file.toPath()
         var10000.add(var10001)
      } finally {
         updatesLock.unlock()
      }
   }
}
