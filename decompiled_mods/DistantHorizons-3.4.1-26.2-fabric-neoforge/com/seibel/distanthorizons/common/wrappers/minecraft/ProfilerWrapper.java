package com.seibel.distanthorizons.common.wrappers.minecraft;

import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IProfilerWrapper;
import net.minecraft.util.profiling.ProfilerFiller;

public class ProfilerWrapper implements IProfilerWrapper {
   public ProfilerFiller profiler;

   public ProfilerWrapper(ProfilerFiller newProfiler) {
      this.profiler = newProfiler;
   }

   @Override
   public IProfilerWrapper.IProfileBlock push(String newSection) {
      this.profiler.push(newSection);
      return new ProfilerWrapper.ProfileBlock(this.profiler);
   }

   @Override
   public void popPush(String newSection) {
      this.profiler.popPush(newSection);
   }

   public static class ProfileBlock implements IProfilerWrapper.IProfileBlock {
      public ProfilerFiller profiler;

      public ProfileBlock(ProfilerFiller newProfiler) {
         this.profiler = newProfiler;
      }

      @Override
      public void close() {
         this.profiler.pop();
      }
   }
}
