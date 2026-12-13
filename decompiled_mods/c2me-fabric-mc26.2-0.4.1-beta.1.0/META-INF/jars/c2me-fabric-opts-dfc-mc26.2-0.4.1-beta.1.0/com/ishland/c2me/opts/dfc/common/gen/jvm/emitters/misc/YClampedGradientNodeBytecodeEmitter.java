package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters.misc;

import com.ishland.c2me.opts.dfc.common.ast.misc.YClampedGradientNode;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import com.ishland.c2me.opts.dfc.common.gen.jvm.InvocationShim;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class YClampedGradientNodeBytecodeEmitter implements BytecodeEmitter<YClampedGradientNode> {
   public static final YClampedGradientNodeBytecodeEmitter INSTANCE = new YClampedGradientNodeBytecodeEmitter();

   public void doBytecodeGenSingle(
      YClampedGradientNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      m.load(2, Type.INT_TYPE);
      m.cast(Type.INT_TYPE, Type.DOUBLE_TYPE);
      m.dconst(node.fromY);
      m.dconst(node.toY);
      m.dconst(node.fromValue);
      m.dconst(node.toValue);
      m.invokestatic(Type.getInternalName(InvocationShim.class), "invokeMathHelperClampedMap", "(DDDDD)D", false);
      m.areturn(Type.DOUBLE_TYPE);
   }

   public void doBytecodeGenMulti(
      YClampedGradientNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer
   ) {
      context.doCountedLoop(m, localVarConsumer, idx -> {
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.load(3, InstructionAdapter.OBJECT_TYPE);
         m.load(idx, Type.INT_TYPE);
         m.aload(Type.INT_TYPE);
         m.cast(Type.INT_TYPE, Type.DOUBLE_TYPE);
         m.dconst(node.fromY);
         m.dconst(node.toY);
         m.dconst(node.fromValue);
         m.dconst(node.toValue);
         m.invokestatic(Type.getInternalName(InvocationShim.class), "invokeMathHelperClampedMap", "(DDDDD)D", false);
         m.astore(Type.DOUBLE_TYPE);
      });
      m.areturn(Type.VOID_TYPE);
   }
}
