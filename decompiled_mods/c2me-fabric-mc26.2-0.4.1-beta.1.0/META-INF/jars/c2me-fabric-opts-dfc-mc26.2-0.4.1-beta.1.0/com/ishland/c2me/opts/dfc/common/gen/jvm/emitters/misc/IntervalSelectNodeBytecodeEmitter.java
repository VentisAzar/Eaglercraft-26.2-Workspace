package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters.misc;

import com.ishland.c2me.opts.dfc.common.ast.misc.IntervalSelectNode;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefD;
import com.ishland.flowsched.util.Assertions;
import java.util.Arrays;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class IntervalSelectNodeBytecodeEmitter implements BytecodeEmitter<IntervalSelectNode> {
   public static final IntervalSelectNodeBytecodeEmitter INSTANCE = new IntervalSelectNodeBytecodeEmitter();

   private IntervalSelectNodeBytecodeEmitter() {
   }

   public void doBytecodeGenSingle(
      IntervalSelectNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      ValuesMethodDefD inputMethod = context.newSingleMethod(node.input);
      Label endLabel = new Label();
      context.callDelegateSingle(m, inputMethod);
      ValuesMethodDefD[] delegates = Arrays.stream(node.functions).map(context::newSingleMethod).toArray(ValuesMethodDefD[]::new);
      genBinarySearch(node.thresholds, delegates, context, m, endLabel, 0, node.thresholds.length);

      for (ValuesMethodDefD delegate : delegates) {
         Assertions.assertTrue(delegate == null);
      }

      m.visitLabel(endLabel);
      m.areturn(Type.DOUBLE_TYPE);
   }

   private static void genBinarySearch(
      double[] thresholds, ValuesMethodDefD[] delegates, BytecodeGen.Context context, InstructionAdapter m, Label endLabel, int fromIndex, int toIndex
   ) {
      Assertions.assertTrue(fromIndex < toIndex);
      int mid = fromIndex + toIndex - 1 >>> 1;
      double midVal = thresholds[mid];
      Label geLabel = new Label();
      m.dup2();
      m.dconst(midVal);
      m.cmpg(Type.DOUBLE_TYPE);
      m.ifge(geLabel);
      if (fromIndex == mid) {
         m.pop2();
         context.callDelegateSingle(m, delegates[fromIndex]);
         m.goTo(endLabel);
         delegates[fromIndex] = null;
      } else {
         genBinarySearch(thresholds, delegates, context, m, endLabel, fromIndex, mid);
      }

      m.visitLabel(geLabel);
      if (mid + 1 == toIndex) {
         m.pop2();
         context.callDelegateSingle(m, delegates[toIndex]);
         m.goTo(endLabel);
         delegates[toIndex] = null;
      } else {
         genBinarySearch(thresholds, delegates, context, m, endLabel, mid + 1, toIndex);
      }
   }

   public void doBytecodeGenMulti(
      IntervalSelectNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      context.delegateAllToSingle(m, localVarConsumer, node);
      m.areturn(Type.VOID_TYPE);
   }
}
