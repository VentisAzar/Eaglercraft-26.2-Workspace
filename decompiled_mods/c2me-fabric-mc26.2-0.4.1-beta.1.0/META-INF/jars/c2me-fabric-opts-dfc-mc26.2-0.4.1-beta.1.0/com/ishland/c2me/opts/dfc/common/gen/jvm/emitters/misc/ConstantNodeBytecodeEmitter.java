package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters.misc;

import com.ishland.c2me.opts.dfc.common.ast.misc.ConstantNode;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import java.util.Arrays;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class ConstantNodeBytecodeEmitter implements BytecodeEmitter<ConstantNode> {
   public static final ConstantNodeBytecodeEmitter INSTANCE = new ConstantNodeBytecodeEmitter();

   private ConstantNodeBytecodeEmitter() {
   }

   public void doBytecodeGenSingle(ConstantNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
      m.dconst(node.getValue());
      m.areturn(Type.DOUBLE_TYPE);
   }

   public void doBytecodeGenMulti(ConstantNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
      m.load(1, InstructionAdapter.OBJECT_TYPE);
      m.dconst(node.getValue());
      m.invokestatic(
         Type.getInternalName(Arrays.class),
         "fill",
         Type.getMethodDescriptor(Type.VOID_TYPE, new Type[]{Type.getType(double[].class), Type.DOUBLE_TYPE}),
         false
      );
      m.areturn(Type.VOID_TYPE);
   }
}
