package com.ishland.c2me.opts.dfc.common.gen.jvm.emitters.misc;

import com.ishland.c2me.opts.dfc.common.ast.misc.RootNode;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeEmitter;
import com.ishland.c2me.opts.dfc.common.gen.jvm.BytecodeGen;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefD;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.InstructionAdapter;

public class RootNodeBytecodeEmitter implements BytecodeEmitter<RootNode> {
   public static final RootNodeBytecodeEmitter INSTANCE = new RootNodeBytecodeEmitter();

   private RootNodeBytecodeEmitter() {
   }

   public void doBytecodeGenSingle(RootNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
      ValuesMethodDefD nextMethod = context.newSingleMethod(node.next);
      context.callDelegateSingle(m, nextMethod);
      m.areturn(Type.DOUBLE_TYPE);
   }

   public void doBytecodeGenMulti(RootNode node, BytecodeGen.Context context, InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer) {
      ValuesMethodDefD nextMethod = context.newMultiMethod(node.next);
      context.callDelegateMulti(m, nextMethod);
      m.areturn(Type.VOID_TYPE);
   }
}
