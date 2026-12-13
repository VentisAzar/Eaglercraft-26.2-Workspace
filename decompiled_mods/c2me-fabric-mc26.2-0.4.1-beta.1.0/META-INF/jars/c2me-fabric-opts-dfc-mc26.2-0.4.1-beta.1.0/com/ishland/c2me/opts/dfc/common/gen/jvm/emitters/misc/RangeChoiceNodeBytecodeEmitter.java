package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters.misc;

import com.ishland.c2me.opts.dfc.common.ast.misc.RangeChoiceNode;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefD;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class RangeChoiceNodeBytecodeEmitter implements BytecodeEmitter<RangeChoiceNode> {
   public static final RangeChoiceNodeBytecodeEmitter INSTANCE = new RangeChoiceNodeBytecodeEmitter();

   private RangeChoiceNodeBytecodeEmitter() {
   }

   public void doBytecodeGenSingle(
      RangeChoiceNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      ValuesMethodDefD inputMethod = context.newSingleMethod(node.input);
      ValuesMethodDefD whenInRangeMethod = context.newSingleMethod(node.whenInRange);
      ValuesMethodDefD whenOutOfRangeMethod = context.newSingleMethod(node.whenOutOfRange);
      int inputValue = localVarConsumer.createLocalVariable("inputValue", Type.DOUBLE_TYPE.getDescriptor());
      context.callDelegateSingle(m, inputMethod);
      m.store(inputValue, Type.DOUBLE_TYPE);
      Label whenOutOfRangeLabel = new Label();
      Label end = new Label();
      m.load(inputValue, Type.DOUBLE_TYPE);
      m.dconst(node.minInclusive);
      m.cmpl(Type.DOUBLE_TYPE);
      m.iflt(whenOutOfRangeLabel);
      m.load(inputValue, Type.DOUBLE_TYPE);
      m.dconst(node.maxExclusive);
      m.cmpg(Type.DOUBLE_TYPE);
      m.ifge(whenOutOfRangeLabel);
      if (whenInRangeMethod.equals(inputMethod)) {
         m.load(inputValue, Type.DOUBLE_TYPE);
      } else {
         context.callDelegateSingle(m, whenInRangeMethod);
      }

      m.goTo(end);
      m.visitLabel(whenOutOfRangeLabel);
      if (whenOutOfRangeMethod.equals(inputMethod)) {
         m.load(inputValue, Type.DOUBLE_TYPE);
      } else {
         context.callDelegateSingle(m, whenOutOfRangeMethod);
      }

      m.visitLabel(end);
      m.areturn(Type.DOUBLE_TYPE);
   }

   public void doBytecodeGenMulti(
      RangeChoiceNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      ValuesMethodDefD inputSingle = context.newSingleMethod(node.input);
      ValuesMethodDefD whenInRangeSingle = context.newSingleMethod(node.whenInRange);
      ValuesMethodDefD whenOutOfRangeSingle = context.newSingleMethod(node.whenOutOfRange);
      ValuesMethodDefD inputMulti = context.newMultiMethod(node.input);
      context.callDelegateMulti(m, inputMulti);
      context.doCountedLoop(m, localVarConsumer, idx -> {
         Label whenOutOfRangeLabel = new Label();
         Label end = new Label();
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.aload(Type.DOUBLE_TYPE);
         m.dconst(node.minInclusive);
         m.cmpl(Type.DOUBLE_TYPE);
         m.iflt(whenOutOfRangeLabel);
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.aload(Type.DOUBLE_TYPE);
         m.dconst(node.maxExclusive);
         m.cmpg(Type.DOUBLE_TYPE);
         m.ifge(whenOutOfRangeLabel);
         if (whenInRangeSingle.equals(inputSingle)) {
            m.load(1, InstructionAdapter.OBJECT_TYPE);
            m.load(idx, Type.INT_TYPE);
            m.aload(Type.DOUBLE_TYPE);
         } else {
            context.callDelegateSingleFromMulti(m, whenInRangeSingle, idx);
         }

         m.goTo(end);
         m.visitLabel(whenOutOfRangeLabel);
         if (whenOutOfRangeSingle.equals(inputSingle)) {
            m.load(1, InstructionAdapter.OBJECT_TYPE);
            m.load(idx, Type.INT_TYPE);
            m.aload(Type.DOUBLE_TYPE);
         } else {
            context.callDelegateSingleFromMulti(m, whenOutOfRangeSingle, idx);
         }

         m.visitLabel(end);
         m.astore(Type.DOUBLE_TYPE);
      });
      m.areturn(Type.VOID_TYPE);
   }
}
