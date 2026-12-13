package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters;

import com.ishland.c2me.opts.dfc.common.ast.unary.AbsNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.AbstractUnaryNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.CubeNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.NegMulNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.SquareNode;
import com.ishland.c2me.opts.dfc.common.ast.unary.SqueezeNode;
import com.ishland.c2me.opts.dfc.common.gen.CodeGenRegistry;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefD;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class UnaryNodeBytecodeEmitters {
   public static void register(CodeGenRegistry<BytecodeEmitter<?>> registry) {
      registry.registerExactMatch(AbsNode.class, UnaryNodeBytecodeEmitters.AbsNodeEmitter.INSTANCE);
      registry.registerExactMatch(CubeNode.class, UnaryNodeBytecodeEmitters.CubeNodeEmitter.INSTANCE);
      registry.registerExactMatch(NegMulNode.class, UnaryNodeBytecodeEmitters.NegMulNodeEmitter.INSTANCE);
      registry.registerExactMatch(SquareNode.class, UnaryNodeBytecodeEmitters.SquareNodeEmitter.INSTANCE);
      registry.registerExactMatch(SqueezeNode.class, UnaryNodeBytecodeEmitters.SqueezeNodeEmitter.INSTANCE);
   }

   public static class AbsNodeEmitter extends UnaryNodeBytecodeEmitters.AbstractGenericUnaryNodeBytecodeEmitter<AbsNode> {
      public static final UnaryNodeBytecodeEmitters.AbsNodeEmitter INSTANCE = new UnaryNodeBytecodeEmitters.AbsNodeEmitter();

      private AbsNodeEmitter() {
      }

      protected void bytecodeGenInstruction(AbsNode node, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         m.invokestatic(Type.getInternalName(Math.class), "abs", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE}), false);
      }
   }

   public abstract static class AbstractGenericUnaryNodeBytecodeEmitter<T extends AbstractUnaryNode> implements BytecodeEmitter<T> {
      public final void doBytecodeGenSingle(T node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         ValuesMethodDefD operandMethod = context.newSingleMethod(node.operand);
         context.callDelegateSingle(m, operandMethod);
         this.bytecodeGenInstruction(node, m, localVarConsumer);
         m.areturn(Type.DOUBLE_TYPE);
      }

      public final void doBytecodeGenMulti(T node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         ValuesMethodDefD operandMethod = context.newMultiMethod(node.operand);
         context.callDelegateMulti(m, operandMethod);
         context.doCountedLoop(m, localVarConsumer, idx -> {
            m.load(1, InstructionAdapter.OBJECT_TYPE);
            m.load(idx, Type.INT_TYPE);
            m.dup2();
            m.aload(Type.DOUBLE_TYPE);
            this.bytecodeGenInstruction(node, m, localVarConsumer);
            m.astore(Type.DOUBLE_TYPE);
         });
         m.areturn(Type.VOID_TYPE);
      }

      protected abstract void bytecodeGenInstruction(T var1, InstructionAdapter var2, BytecodeGen.Context.LocalVarConsumer var3);
   }

   public static class CubeNodeEmitter extends UnaryNodeBytecodeEmitters.AbstractGenericUnaryNodeBytecodeEmitter<CubeNode> {
      public static final UnaryNodeBytecodeEmitters.CubeNodeEmitter INSTANCE = new UnaryNodeBytecodeEmitters.CubeNodeEmitter();

      private CubeNodeEmitter() {
      }

      protected void bytecodeGenInstruction(CubeNode node, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         m.dup2();
         m.dup2();
         m.mul(Type.DOUBLE_TYPE);
         m.mul(Type.DOUBLE_TYPE);
      }
   }

   public static class NegMulNodeEmitter extends UnaryNodeBytecodeEmitters.AbstractGenericUnaryNodeBytecodeEmitter<NegMulNode> {
      public static final UnaryNodeBytecodeEmitters.NegMulNodeEmitter INSTANCE = new UnaryNodeBytecodeEmitters.NegMulNodeEmitter();

      private NegMulNodeEmitter() {
      }

      protected void bytecodeGenInstruction(NegMulNode node, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         int v = localVarConsumer.createLocalVariable("v", Type.DOUBLE_TYPE.getDescriptor());
         m.store(v, Type.DOUBLE_TYPE);
         Label negMulLabel = new Label();
         Label end = new Label();
         m.load(v, Type.DOUBLE_TYPE);
         m.dconst(0.0);
         m.cmpl(Type.DOUBLE_TYPE);
         m.ifle(negMulLabel);
         m.load(v, Type.DOUBLE_TYPE);
         m.goTo(end);
         m.visitLabel(negMulLabel);
         m.load(v, Type.DOUBLE_TYPE);
         m.dconst(node.negMul);
         m.mul(Type.DOUBLE_TYPE);
         m.visitLabel(end);
      }
   }

   public static class SquareNodeEmitter extends UnaryNodeBytecodeEmitters.AbstractGenericUnaryNodeBytecodeEmitter<SquareNode> {
      public static final UnaryNodeBytecodeEmitters.SquareNodeEmitter INSTANCE = new UnaryNodeBytecodeEmitters.SquareNodeEmitter();

      private SquareNodeEmitter() {
      }

      protected void bytecodeGenInstruction(SquareNode node, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         m.dup2();
         m.mul(Type.DOUBLE_TYPE);
      }
   }

   public static class SqueezeNodeEmitter extends UnaryNodeBytecodeEmitters.AbstractGenericUnaryNodeBytecodeEmitter<SqueezeNode> {
      public static final UnaryNodeBytecodeEmitters.SqueezeNodeEmitter INSTANCE = new UnaryNodeBytecodeEmitters.SqueezeNodeEmitter();

      private SqueezeNodeEmitter() {
      }

      protected void bytecodeGenInstruction(SqueezeNode node, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
         m.dconst(-1.0);
         m.invokestatic(
            Type.getInternalName(Math.class), "max", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}), false
         );
         m.dconst(1.0);
         m.invokestatic(
            Type.getInternalName(Math.class), "min", Type.getMethodDescriptor(Type.DOUBLE_TYPE, new Type[]{Type.DOUBLE_TYPE, Type.DOUBLE_TYPE}), false
         );
         int v = localVarConsumer.createLocalVariable("v", Type.DOUBLE_TYPE.getDescriptor());
         m.store(v, Type.DOUBLE_TYPE);
         m.load(v, Type.DOUBLE_TYPE);
         m.dconst(2.0);
         m.div(Type.DOUBLE_TYPE);
         m.load(v, Type.DOUBLE_TYPE);
         m.dup2();
         m.dup2();
         m.mul(Type.DOUBLE_TYPE);
         m.mul(Type.DOUBLE_TYPE);
         m.dconst(24.0);
         m.div(Type.DOUBLE_TYPE);
         m.sub(Type.DOUBLE_TYPE);
      }
   }
}
