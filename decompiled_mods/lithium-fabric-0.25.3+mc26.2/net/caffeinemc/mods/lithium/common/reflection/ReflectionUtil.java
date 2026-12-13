package net.caffeinemc.mods.lithium.common.reflection;

import java.util.WeakHashMap;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ReflectionUtil {
   private static final String REMAPPED_ON_ENTITY_COLLISION = "entityInside";
   private static final WeakHashMap<Class<?>, Boolean> CACHED_IS_ENTITY_TOUCHABLE = new WeakHashMap<>();

   public static boolean hasMethodOverride(Class<?> clazz, Class<?> superclass, boolean fallbackResult, String methodName, Class<?>... methodArgs) {
      while (clazz != null && clazz != superclass && superclass.isAssignableFrom(clazz)) {
         try {
            clazz.getDeclaredMethod(methodName, methodArgs);
            return true;
         } catch (NoSuchMethodException e) {
            clazz = clazz.getSuperclass();
         } catch (NoClassDefFoundError error) {
            Logger logger = LogManager.getLogger("Lithium Class Analysis");
            logger.warn(
               "Lithium Class Analysis Error: Class {} cannot be analysed, because getting declared methods crashes with NoClassDefFoundError: {}. This is usually caused by modded entities declaring methods that have a return type or parameter type that is annotated with @Environment(value=EnvType.CLIENT). Loading the type is not possible, because it only exists in the CLIENT environment. The recommended fix is to annotate the method with this argument or return type with the same annotation. Lithium handles this error by assuming the class cannot be included in some optimizations.",
               clazz.getName(),
               error.getMessage()
            );
            return fallbackResult;
         } catch (Throwable e) {
            String crashedClass = clazz.getName();
            CrashReport crashReport = CrashReport.forThrowable(e, "Lithium Class Analysis");
            CrashReportCategory crashReportSection = crashReport.addCategory(e.getClass() + " when getting declared methods.");
            crashReportSection.setDetail("Analyzed class", crashedClass);
            crashReportSection.setDetail("Analyzed method name", methodName);
            crashReportSection.setDetail("Analyzed method args", methodArgs);
            throw new ReportedException(crashReport);
         }
      }

      return false;
   }

   public static boolean isBlockStateEntityTouchable(BlockState operand) {
      Class<? extends Block> blockClazz = (Class<? extends Block>)operand.getBlock().getClass();
      Boolean result = CACHED_IS_ENTITY_TOUCHABLE.get(blockClazz);
      if (result != null) {
         return result;
      }

      boolean res = hasMethodOverride(blockClazz, BlockBehaviour.class, true, "entityInside", BlockState.class, Level.class, BlockPos.class, Entity.class);
      CACHED_IS_ENTITY_TOUCHABLE.put(blockClazz, res);
      return res;
   }
}
