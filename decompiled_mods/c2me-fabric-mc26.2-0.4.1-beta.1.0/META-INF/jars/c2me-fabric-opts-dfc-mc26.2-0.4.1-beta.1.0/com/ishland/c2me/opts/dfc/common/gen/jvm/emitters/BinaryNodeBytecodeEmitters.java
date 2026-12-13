package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters;

import com.ishland.c2me.opts.dfc.common.ast.binary.AbstractBinaryNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.AddNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.DivNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MaxNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MaxShortNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MinNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MinShortNode;
import com.ishland.c2me.opts.dfc.common.ast.binary.MulNode;
import com.ishland.c2me.opts.dfc.common.gen.CodeGenRegistry;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefD;
import com.ishland.c2me.opts.dfc.common.util.ArrayCache;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class BinaryNodeBytecodeEmitters {
   public static void register(CodeGenRegistry<BytecodeEmitter<?>> registry) {
      registry.registerExactMatch(AddNode.class, BinaryNodeBytecodeEmitters.AddNodeEmitter.INSTANCE);
      registry.registerExactMatch(DivNode.class, BinaryNodeBytecodeEmitters.DivNodeEmitter.INSTANCE);
      registry.registerExactMatch(MaxNode.class, BinaryNodeBytecodeEmitters.MaxNodeEmitter.INSTANCE);
      registry.registerExactMatch(MaxShortNode.class, BinaryNodeBytecodeEmitters.MaxShortNodeEmitter.INSTANCE);
      registry.registerExactMatch(MinNode.class, BinaryNodeBytecodeEmitters.MinNodeEmitter.INSTANCE);
      registry.registerExactMatch(MinShortNode.class, BinaryNodeBytecodeEmitters.MinShortNodeEmitter.INSTANCE);
      registry.registerExactMatch(MulNode.class, BinaryNodeBytecodeEmitters.MulNodeEmitter.INSTANCE);
   }

   public abstract static class AbstractGenericBinaryNodeBytecodeEmitter<T extends AbstractBinaryNode> implements BytecodeEmitter<T> {
      public final void doBytecodeGenSingle(T node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         ValuesMethodDefD leftMethod = context.newSingleMethod(node.left);
         ValuesMethodDefD rightMethod = context.newSingleMethod(node.right);
         context.callDelegateSingle(m, leftMethod);
         context.callDelegateSingle(m, rightMethod);
         this.bytecodeGenSingleBody(node, m);
      }

      public final void doBytecodeGenMulti(T node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         ValuesMethodDefD leftMethod = context.newMultiMethod(node.left);
         ValuesMethodDefD rightMethod = context.newMultiMethod(node.right);
         if (leftMethod.isConst()) {
            context.callDelegateMulti(m, rightMethod);
            context.doCountedLoop(m, localVarConsumer, idx -> this.bytecodeGenConstMultiBody(node, m, idx, leftMethod.constValue()));
         } else {
            int res1 = localVarConsumer.createLocalVariable("res1", Type.getDescriptor(double[].class));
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
            m.store(res1, InstructionAdapter.OBJECT_TYPE);
            context.callDelegateMulti(m, leftMethod);
            context.callDelegateMulti(m, rightMethod, res1);
            context.doCountedLoop(m, localVarConsumer, idx -> this.bytecodeGenMultiBody(node, m, idx, res1));
            m.load(6, InstructionAdapter.OBJECT_TYPE);
            m.load(res1, InstructionAdapter.OBJECT_TYPE);
            m.invokevirtual(
               Type.getInternalName(ArrayCache.class), "recycle", Type.getMethodDescriptor(Type.VOID_TYPE, new Type[]{Type.getType(double[].class)}), false
            );
         }

         m.areturn(Type.VOID_TYPE);
      }

      protected abstract void bytecodeGenInstruction(InstructionAdapter var1);

      protected void bytecodeGenSingleBody(T node, InstructionAdapter m) {
         this.bytecodeGenInstruction(m);
         m.areturn(Type.DOUBLE_TYPE);
      }

      protected void bytecodeGenMultiBody(T node, InstructionAdapter m, int idx, int res1) {
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.dup2();
         m.aload(Type.DOUBLE_TYPE);
         m.load(res1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.aload(Type.DOUBLE_TYPE);
         this.bytecodeGenInstruction(m);
         m.astore(Type.DOUBLE_TYPE);
      }

      protected void bytecodeGenConstMultiBody(T node, InstructionAdapter m, int idx, double constLeft) {
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.dconst(constLeft);
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.aload(Type.DOUBLE_TYPE);
         this.bytecodeGenInstruction(m);
         m.astore(Type.DOUBLE_TYPE);
      }
   }

   public static class AddNodeEmitter extends BinaryNodeBytecodeEmitters.AbstractGenericBinaryNodeBytecodeEmitter<AddNode> {
      public static final BinaryNodeBytecodeEmitters.AddNodeEmitter INSTANCE = new BinaryNodeBytecodeEmitters.AddNodeEmitter();

      private AddNodeEmitter() {
      }

      @Override
      protected void bytecodeGenInstruction(InstructionAdapter m) {
         m.add(Type.DOUBLE_TYPE);
      }
   }

   public static class DivNodeEmitter extends BinaryNodeBytecodeEmitters.AbstractGenericBinaryNodeBytecodeEmitter<DivNode> {
      public static final BinaryNodeBytecodeEmitters.DivNodeEmitter INSTANCE = new BinaryNodeBytecodeEmitters.DivNodeEmitter();

      private DivNodeEmitter() {
      }

      @Override
      protected void bytecodeGenInstruction(InstructionAdapter m) {
         m.div(Type.DOUBLE_TYPE);
      }
   }

   public static class MaxNodeEmitter extends BinaryNodeBytecodeEmitters.AbstractGenericBinaryNodeBytecodeEmitter<MaxNode> {
      public static final BinaryNodeBytecodeEmitters.MaxNodeEmitter INSTANCE = new BinaryNodeBytecodeEmitters.MaxNodeEmitter();

      private MaxNodeEmitter() {
      }

      @Override
      protected void bytecodeGenInstruction(InstructionAdapter m) {
         m.invokestatic(
            Type.getInternalName(Math.class), "max", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}), false
         );
      }
   }

   public static class MaxShortNodeEmitter implements BytecodeEmitter<MaxShortNode> {
      public static final BinaryNodeBytecodeEmitters.MaxShortNodeEmitter INSTANCE = new BinaryNodeBytecodeEmitters.MaxShortNodeEmitter();

      private MaxShortNodeEmitter() {
      }

      public void doBytecodeGenSingle(
         MaxShortNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
      ) {
         ValuesMethodDefD leftMethod = context.newSingleMethod(node.left);
         ValuesMethodDefD rightMethod = context.newSingleMethod(node.right);
         Label minLabel = new Label();
         context.callDelegateSingle(m, leftMethod);
         m.dup2();
         m.dconst(node.rightMax);
         m.cmpl(Type.DOUBLE_TYPE);
         m.ifle(minLabel);
         m.areturn(Type.DOUBLE_TYPE);
         m.visitLabel(minLabel);
         context.callDelegateSingle(m, rightMethod);
         m.invokestatic(
            Type.getInternalName(Math.class), "max", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}), false
         );
         m.areturn(Type.DOUBLE_TYPE);
      }

      public void doBytecodeGenMulti(
         MaxShortNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
      ) {
         ValuesMethodDefD leftMethod = context.newMultiMethod(node.left);
         ValuesMethodDefD rightMethodSingle = context.newSingleMethod(node.right);
         context.callDelegateMulti(m, leftMethod);
         context.doCountedLoop(
            m,
            localVarConsumer,
            idx -> {
               Label minLabel = new Label();
               Label end = new Label();
               m.load(1, InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.load(1, InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.aload(Type.DOUBLE_TYPE);
               m.dup2();
               m.dconst(node.rightMax);
               m.cmpl(Type.DOUBLE_TYPE);
               m.ifle(minLabel);
               m.goTo(end);
               m.visitLabel(minLabel);
               context.callDelegateSingleFromMulti(m, rightMethodSingle, idx);
               m.invokestatic(
                  Type.getInternalName(Math.class), "max", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}), false
               );
               m.visitLabel(end);
               m.astore(Type.DOUBLE_TYPE);
            }
         );
         m.areturn(Type.VOID_TYPE);
      }
   }

   public static class MinNodeEmitter extends BinaryNodeBytecodeEmitters.AbstractGenericBinaryNodeBytecodeEmitter<MinNode> {
      public static final BinaryNodeBytecodeEmitters.MinNodeEmitter INSTANCE = new BinaryNodeBytecodeEmitters.MinNodeEmitter();

      private MinNodeEmitter() {
      }

      @Override
      protected void bytecodeGenInstruction(InstructionAdapter m) {
         m.invokestatic(
            Type.getInternalName(Math.class), "min", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}), false
         );
      }
   }

   public static class MinShortNodeEmitter implements BytecodeEmitter<MinShortNode> {
      public static final BinaryNodeBytecodeEmitters.MinShortNodeEmitter INSTANCE = new BinaryNodeBytecodeEmitters.MinShortNodeEmitter();

      private MinShortNodeEmitter() {
      }

      public void doBytecodeGenSingle(
         MinShortNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
      ) {
         ValuesMethodDefD leftMethod = context.newSingleMethod(node.left);
         ValuesMethodDefD rightMethod = context.newSingleMethod(node.right);
         Label minLabel = new Label();
         context.callDelegateSingle(m, leftMethod);
         m.dup2();
         m.dconst(node.rightMin);
         m.cmpg(Type.DOUBLE_TYPE);
         m.ifge(minLabel);
         m.areturn(Type.DOUBLE_TYPE);
         m.visitLabel(minLabel);
         context.callDelegateSingle(m, rightMethod);
         m.invokestatic(
            Type.getInternalName(Math.class), "min", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}), false
         );
         m.areturn(Type.DOUBLE_TYPE);
      }

      public void doBytecodeGenMulti(
         MinShortNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
      ) {
         ValuesMethodDefD leftMethod = context.newMultiMethod(node.left);
         ValuesMethodDefD rightMethodSingle = context.newSingleMethod(node.right);
         context.callDelegateMulti(m, leftMethod);
         context.doCountedLoop(
            m,
            localVarConsumer,
            idx -> {
               Label minLabel = new Label();
               Label end = new Label();
               m.load(1, InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.load(1, InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.aload(Type.DOUBLE_TYPE);
               m.dup2();
               m.dconst(node.rightMin);
               m.cmpg(Type.DOUBLE_TYPE);
               m.ifge(minLabel);
               m.goTo(end);
               m.visitLabel(minLabel);
               context.callDelegateSingleFromMulti(m, rightMethodSingle, idx);
               m.invokestatic(
                  Type.getInternalName(Math.class), "min", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}), false
               );
               m.visitLabel(end);
               m.astore(Type.DOUBLE_TYPE);
            }
         );
         m.areturn(Type.VOID_TYPE);
      }
   }

   public static class MulNodeEmitter implements BytecodeEmitter<MulNode> {
      public static final BinaryNodeBytecodeEmitters.MulNodeEmitter INSTANCE = new BinaryNodeBytecodeEmitters.MulNodeEmitter();

      private MulNodeEmitter() {
      }

      public void doBytecodeGenSingle(MulNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         ValuesMethodDefD leftMethod = context.newSingleMethod(node.left);
         ValuesMethodDefD rightMethod = context.newSingleMethod(node.right);
         if (leftMethod.isConst()) {
            if (leftMethod.constValue() == 0.0) {
               m.dconst(0.0);
            } else {
               m.dconst(leftMethod.constValue());
               context.callDelegateSingle(m, rightMethod);
               m.mul(Type.DOUBLE_TYPE);
            }
         } else {
            Label notZero = new Label();
            context.callDelegateSingle(m, leftMethod);
            m.dup2();
            m.dconst(0.0);
            m.cmpl(Type.DOUBLE_TYPE);
            m.ifne(notZero);
            m.dconst(0.0);
            m.areturn(Type.DOUBLE_TYPE);
            m.visitLabel(notZero);
            context.callDelegateSingle(m, rightMethod);
            m.mul(Type.DOUBLE_TYPE);
         }

         m.areturn(Type.DOUBLE_TYPE);
      }

      public void doBytecodeGenMulti(MulNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         ValuesMethodDefD leftMethod = context.newMultiMethod(node.left);
         if (leftMethod.isConst()) {
            if (leftMethod.constValue() == 0.0) {
               context.callDelegateMulti(m, leftMethod);
            } else {
               ValuesMethodDefD rightMethod = context.newMultiMethod(node.right);
               context.callDelegateMulti(m, rightMethod);
               context.doCountedLoop(m, localVarConsumer, idx -> {
                  m.load(1, InstructionAdapter.OBJECT_TYPE);
                  m.load(idx, Type.INT_TYPE);
                  m.dconst(leftMethod.constValue());
                  m.load(1, InstructionAdapter.OBJECT_TYPE);
                  m.load(idx, Type.INT_TYPE);
                  m.aload(Type.DOUBLE_TYPE);
                  m.mul(Type.DOUBLE_TYPE);
                  m.astore(Type.DOUBLE_TYPE);
               });
            }
         } else {
            ValuesMethodDefD rightMethodSingle = context.newSingleMethod(node.right);
            context.callDelegateMulti(m, leftMethod);
            context.doCountedLoop(m, localVarConsumer, idx -> {
               Label minLabel = new Label();
               Label end = new Label();
               m.load(1, InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.load(1, InstructionAdapter.OBJECT_TYPE);
               m.load(idx, Type.INT_TYPE);
               m.aload(Type.DOUBLE_TYPE);
               m.dup2();
               m.dconst(0.0);
               m.cmpl(Type.DOUBLE_TYPE);
               m.ifne(minLabel);
               m.pop2();
               m.dconst(0.0);
               m.goTo(end);
               m.visitLabel(minLabel);
               context.callDelegateSingleFromMulti(m, rightMethodSingle, idx);
               m.mul(Type.DOUBLE_TYPE);
               m.visitLabel(end);
               m.astore(Type.DOUBLE_TYPE);
            });
         }

         m.areturn(Type.VOID_TYPE);
      }
   }
}
