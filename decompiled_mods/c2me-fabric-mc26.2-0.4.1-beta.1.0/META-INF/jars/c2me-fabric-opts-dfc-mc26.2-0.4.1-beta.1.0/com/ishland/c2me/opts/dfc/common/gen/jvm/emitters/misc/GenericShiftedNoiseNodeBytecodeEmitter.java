package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters.misc;

import com.ishland.c2me.opts.dfc.common.ast.noise.GenericShiftedNoiseNode;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import com.ishland.c2me.opts.dfc.common.gen.jvm.InvocationShim;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefD;
import com.ishland.c2me.opts.dfc.common.util.ArrayCache;
import net.minecraft.world.level.levelgen.DensityFunction.NoiseHolder;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class GenericShiftedNoiseNodeBytecodeEmitter implements BytecodeEmitter<GenericShiftedNoiseNode> {
   public static final GenericShiftedNoiseNodeBytecodeEmitter INSTANCE = new GenericShiftedNoiseNodeBytecodeEmitter();

   private GenericShiftedNoiseNodeBytecodeEmitter() {
   }

   public void doBytecodeGenSingle(
      GenericShiftedNoiseNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      String noiseField = context.newField(NoiseHolder.class, node.noise);
      ValuesMethodDefD inputXMethod = context.newSingleMethod(node.inputX);
      ValuesMethodDefD inputYMethod = context.newSingleMethod(node.inputY);
      ValuesMethodDefD inputZMethod = context.newSingleMethod(node.inputZ);
      m.load(0, InstructionAdapter.OBJECT_TYPE);
      m.getfield(context.className, noiseField, Type.getDescriptor(NoiseHolder.class));
      context.callDelegateSingle(m, inputXMethod);
      context.callDelegateSingle(m, inputYMethod);
      context.callDelegateSingle(m, inputZMethod);
      m.invokestatic(
         Type.getInternalName(InvocationShim.class),
         "invokeDensityFunctionNoiseSample",
         Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.getType(NoiseHolder.class), Type.DOUBLE_TYPE, Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}),
         false
      );
      m.areturn(Type.DOUBLE_TYPE);
   }

   public void doBytecodeGenMulti(
      GenericShiftedNoiseNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      String noiseField = context.newField(NoiseHolder.class, node.noise);
      ValuesMethodDefD inputXMethod = context.newMultiMethod(node.inputX);
      ValuesMethodDefD inputYMethod = context.newMultiMethod(node.inputY);
      ValuesMethodDefD inputZMethod = context.newMultiMethod(node.inputZ);
      boolean eliminatedX = inputXMethod.isConst();
      boolean eliminatedY = inputYMethod.isConst();
      boolean eliminatedZ = inputZMethod.isConst();
      int arraysNeeded = (!eliminatedX ? 1 : 0) + (!eliminatedY ? 1 : 0) + (!eliminatedZ ? 1 : 0);
      int[] arrays = new int[arraysNeeded];
      if (arraysNeeded >= 1) {
         arrays[0] = 1;
      }

      if (arraysNeeded >= 2) {
         arrays[1] = localVarConsumer.createLocalVariable("res1", Type.getDescriptor(double[].class));
         m.load(6, InstructionAdapter.OBJECT_TYPE);
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.arraylength();
         m.iconst(0);
         m.invokevirtual(
            Type.getInternalName(ArrayCache.class),
            "getDoubleArray",
            Type.getMethodDescriptor(Type.getType(double[].class), new Type[]{Type.INT_TYPE, Type.BOOLEAN_TYPE}),
            false
         );
         m.store(arrays[1], InstructionAdapter.OBJECT_TYPE);
      }

      if (arraysNeeded >= 3) {
         arrays[2] = localVarConsumer.createLocalVariable("res2", Type.getDescriptor(double[].class));
         m.load(6, InstructionAdapter.OBJECT_TYPE);
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.arraylength();
         m.iconst(0);
         m.invokevirtual(
            Type.getInternalName(ArrayCache.class),
            "getDoubleArray",
            Type.getMethodDescriptor(Type.getType(double[].class), new Type[]{Type.INT_TYPE, Type.BOOLEAN_TYPE}),
            false
         );
         m.store(arrays[2], InstructionAdapter.OBJECT_TYPE);
      }

      int arrIdx = 0;
      if (!eliminatedX) {
         context.callDelegateMulti(m, inputXMethod, arrays[arrIdx++]);
      }

      if (!eliminatedY) {
         context.callDelegateMulti(m, inputYMethod, arrays[arrIdx++]);
      }

      if (!eliminatedZ) {
         context.callDelegateMulti(m, inputZMethod, arrays[arrIdx++]);
      }

      context.doCountedLoop(
         m,
         localVarConsumer,
         idx -> {
            m.load(1, InstructionAdapter.OBJECT_TYPE);
            m.load(idx, Type.INT_TYPE);
            m.load(0, InstructionAdapter.OBJECT_TYPE);
            m.getfield(context.className, noiseField, Type.getDescriptor(NoiseHolder.class));
            int arrIdxx = 0;
            if (!eliminatedX) {
               m.load(arrays[arrIdxx++], InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.aload(Type.DOUBLE_TYPE);
            } else {
               m.dconst(inputXMethod.constValue());
            }

            if (!eliminatedY) {
               m.load(arrays[arrIdxx++], InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.aload(Type.DOUBLE_TYPE);
            } else {
               m.dconst(inputYMethod.constValue());
            }

            if (!eliminatedZ) {
               m.load(arrays[arrIdxx++], InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.aload(Type.DOUBLE_TYPE);
            } else {
               m.dconst(inputZMethod.constValue());
            }

            m.invokestatic(
               Type.getInternalName(InvocationShim.class),
               "invokeDensityFunctionNoiseSample",
               Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.getType(NoiseHolder.class), Type.DOUBLE_TYPE, Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}),
               false
            );
            m.astore(Type.DOUBLE_TYPE);
         }
      );

      for (int i = 1; i < arrays.length; i++) {
         m.load(6, InstructionAdapter.OBJECT_TYPE);
         m.load(arrays[i], InstructionAdapter.OBJECT_TYPE);
         m.invokevirtual(
            Type.getInternalName(ArrayCache.class), "recycle", Type.getMethodDescriptor(Type.VOID_TYPE, new Type[]{Type.getType(double[].class)}), false
         );
      }

      m.areturn(Type.VOID_TYPE);
   }
}
