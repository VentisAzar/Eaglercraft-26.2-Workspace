package com.ishland.c2me.opts.dfc.common.gen.jvm;

import com.ishland.c2me.opts.dfc.common.ast.AstNode;
import com.ishland.c2me.opts.dfc.common.ast.EvalType;
import com.ishland.c2me.opts.dfc.common.ast.McToAst;
import com.ishland.c2me.opts.dfc.common.ast.misc.CacheLikeNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.ConstantNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.RootNode;
import com.ishland.c2me.opts.dfc.common.ast.misc.YClampedGradientNode;
import com.ishland.c2me.opts.dfc.common.ast.opto.OptoPasses;
import com.ishland.c2me.opts.dfc.common.gen.GenDumper;
import com.ishland.c2me.opts.dfc.common.gen.meta.ValuesMethodDefD;
import com.ishland.c2me.opts.dfc.common.util.ArrayCache;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.Hash.Strategy;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMaps;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.Object2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.DensityFunctions.Marker;
import net.minecraft.world.level.levelgen.DensityFunctions.Spline.Coordinate;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.AnalyzerAdapter;
import org.objectweb.asm.commons.InstructionAdapter;

public class BytecodeGen {
   private static final AtomicLong ordinal = new AtomicLong();
   public static final Strategy<AstNode> RELAXED_STRATEGY = new Strategy<AstNode>() {
      public int hashCode(AstNode o) {
         return o.relaxedHashCode();
      }

      public boolean equals(AstNode a, AstNode b) {
         return a.relaxedEquals(b);
      }
   };
   private static final Object2ReferenceMap<AstNode, Class<?>> compilationCache = Object2ReferenceMaps.synchronize(
      new Object2ReferenceOpenCustomHashMap(RELAXED_STRATEGY)
   );

   public static DensityFunction compile(
      String name,
      DensityFunction densityFunction,
      Reference2ReferenceMap<DensityFunction, OptoPasses.AstPair> optoCache,
      Reference2ReferenceMap<DensityFunction, DensityFunction> tempCache
   ) {
      DensityFunction cached = (DensityFunction)tempCache.get(densityFunction);
      if (cached != null) {
         return cached;
      } else {
         OptoPasses.AstPair pair = (OptoPasses.AstPair)optoCache.computeIfAbsent(densityFunction, df -> OptoPasses.optimize(McToAst.toAst(df)));
         if (pair.optimized() instanceof ConstantNode constantNode) {
            return DensityFunctions.constant(constantNode.getValue());
         } else {
            if (pair.optimized() instanceof YClampedGradientNode) {
               return densityFunction;
            }

            CompiledDensityFunction compiled = new CompiledDensityFunction(compile0(name, pair), densityFunction);
            tempCache.put(densityFunction, compiled);
            return compiled;
         }
      }
   }

   public static synchronized CompiledEntry compile0(String dfName, OptoPasses.AstPair pair) {
      AstNode node = pair.optimized();
      Class<?> cached = (Class<?>)compilationCache.get(node);
      ClassWriter writer = new ClassWriter(3);
      String name = cached != null ? String.format("DfcCompiled_discarded_%s", dfName) : String.format("DfcCompiled_%d_%s", ordinal.getAndIncrement(), dfName);
      writer.visit(65, 17, name, null, Type.getInternalName(Object.class), new String[]{Type.getInternalName(CompiledEntry.class)});
      RootNode rootNode = new RootNode(node);
      BytecodeGen.Context genContext = new BytecodeGen.Context(writer, name);
      genContext.newSingleMethod0(
         (adapter, localVarConsumer) -> BytecodeGenRegistry.doBytecodeGenSingle(rootNode, genContext, adapter, localVarConsumer), "evalSingle", true
      );
      genContext.newMultiMethod0(
         (adapter, localVarConsumer) -> BytecodeGenRegistry.doBytecodeGenMulti(rootNode, genContext, adapter, localVarConsumer), "evalMulti", true
      );
      Object[] args = genContext.args
         .entrySet()
         .stream()
         .sorted(Comparator.comparingInt(o -> ((BytecodeGen.Context.FieldRecord)o.getValue()).ordinal()))
         .map(Entry::getKey)
         .toArray(Object[]::new);
      if (cached != null) {
         try {
            return (CompiledEntry)cached.getConstructor(Object[].class).newInstance((Object)args);
         } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
         }
      } else {
         genConstructor(genContext);
         genGetArgs(genContext);
         genNewInstance(genContext);
         byte[] bytes = writer.toByteArray();
         Path dumpedClass = GenDumper.dumpClass(genContext.className, bytes);
         GenDumper.dumpDot(genContext.className, dumpedClass, Map.of("root", pair));
         Class<?> defined = defineClass(genContext.className, bytes);
         compilationCache.put(node, defined);

         try {
            return (CompiledEntry)defined.getConstructor(Object[].class).newInstance((Object)args);
         } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
         }
      }
   }

   private static void genConstructor(BytecodeGen.Context context) {
      InstructionAdapter m = new InstructionAdapter(
         new AnalyzerAdapter(
            context.className,
            1,
            "<init>",
            Type.getMethodDescriptor(Type.VOID_TYPE, new Type[]{Type.getType(Object[].class)}),
            context.classWriter.visitMethod(1, "<init>", Type.getMethodDescriptor(Type.VOID_TYPE, new Type[]{Type.getType(Object[].class)}), null, null)
         )
      );
      Label start = new Label();
      Label end = new Label();
      m.visitLabel(start);
      m.load(0, InstructionAdapter.OBJECT_TYPE);
      m.invokespecial(Type.getInternalName(Object.class), "<init>", Type.getMethodDescriptor(Type.VOID_TYPE, new Type[0]), false);

      for (Entry<Object, BytecodeGen.Context.FieldRecord> entry : context.args
         .entrySet()
         .stream()
         .sorted(Comparator.comparingInt(o -> ((BytecodeGen.Context.FieldRecord)o.getValue()).ordinal()))
         .toList()) {
         String name = entry.getValue().name();
         Class<?> type = entry.getValue().type();
         int ordinal = entry.getValue().ordinal();
         m.load(0, InstructionAdapter.OBJECT_TYPE);
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.iconst(ordinal);
         m.aload(InstructionAdapter.OBJECT_TYPE);
         m.checkcast(Type.getType(type));
         m.putfield(context.className, name, Type.getDescriptor(type));
      }

      for (String postProcessingMethod : context.postProcessMethods.stream().sorted().toList()) {
         m.load(0, InstructionAdapter.OBJECT_TYPE);
         m.invokevirtual(context.className, postProcessingMethod, "()V", false);
      }

      m.areturn(Type.VOID_TYPE);
      m.visitLabel(end);
      m.visitLocalVariable("this", context.classDesc, null, start, end, 0);
      m.visitLocalVariable("args", Type.getDescriptor(Object[].class), null, start, end, 1);
      m.visitMaxs(0, 0);
   }

   private static void genGetArgs(BytecodeGen.Context context) {
      InstructionAdapter m = new InstructionAdapter(
         new AnalyzerAdapter(
            context.className,
            17,
            "getArgs",
            Type.getMethodDescriptor(Type.getType(Object[].class), new Type[0]),
            context.classWriter.visitMethod(17, "getArgs", Type.getMethodDescriptor(Type.getType(Object[].class), new Type[0]), null, null)
         )
      );
      Label start = new Label();
      Label end = new Label();
      m.visitLabel(start);
      m.iconst(context.args.size());
      m.newarray(InstructionAdapter.OBJECT_TYPE);
      int index = 0;

      for (Entry<Object, BytecodeGen.Context.FieldRecord> entry : context.args
         .entrySet()
         .stream()
         .sorted(Comparator.comparingInt(o -> ((BytecodeGen.Context.FieldRecord)o.getValue()).ordinal()))
         .toList()) {
         String name = entry.getValue().name();
         Class<?> type = entry.getValue().type();
         m.dup();
         m.iconst(index++);
         m.load(0, InstructionAdapter.OBJECT_TYPE);
         m.getfield(context.className, name, Type.getDescriptor(type));
         m.astore(InstructionAdapter.OBJECT_TYPE);
      }

      m.areturn(InstructionAdapter.OBJECT_TYPE);
      m.visitLabel(end);
      m.visitLocalVariable("this", context.classDesc, null, start, end, 0);
      m.visitLocalVariable("args", Type.getDescriptor(Object[].class), null, start, end, 1);
      m.visitMaxs(0, 0);
   }

   private static void genNewInstance(BytecodeGen.Context context) {
      InstructionAdapter m = new InstructionAdapter(
         new AnalyzerAdapter(
            context.className,
            17,
            "newInstance",
            Type.getMethodDescriptor(Type.getType(CompiledEntry.class), new Type[]{Type.getType(Object[].class)}),
            context.classWriter
               .visitMethod(
                  17, "newInstance", Type.getMethodDescriptor(Type.getType(CompiledEntry.class), new Type[]{Type.getType(Object[].class)}), null, null
               )
         )
      );
      Label start = new Label();
      Label end = new Label();
      m.visitLabel(start);
      m.anew(Type.getType(context.classDesc));
      m.dup();
      m.load(1, InstructionAdapter.OBJECT_TYPE);
      m.invokespecial(context.className, "<init>", Type.getMethodDescriptor(Type.VOID_TYPE, new Type[]{Type.getType(Object[].class)}), false);
      m.areturn(InstructionAdapter.OBJECT_TYPE);
      m.visitLabel(end);
      m.visitLocalVariable("this", context.classDesc, null, start, end, 0);
      m.visitLocalVariable("args", Type.getDescriptor(Object[].class), null, start, end, 1);
      m.visitMaxs(0, 0);
   }

   private static Class<?> defineClass(String className, byte[] bytes) {
      ClassLoader classLoader = new ClassLoader(BytecodeGen.class.getClassLoader()) {
         @Override
         public Class<?> loadClass(String name) throws ClassNotFoundException {
            return name.equals(className) ? super.defineClass(name, bytes, 0, bytes.length) : super.loadClass(name);
         }
      };

      try {
         return classLoader.loadClass(className);
      } catch (ClassNotFoundException e) {
         throw new RuntimeException(e);
      }
   }

   public static class Context {
      public static final String SINGLE_DESC = Type.getMethodDescriptor(
         Type.getType(double.class), new Type[]{Type.getType(int.class), Type.getType(int.class), Type.getType(int.class), Type.getType(EvalType.class)}
      );
      public static final String MULTI_DESC = Type.getMethodDescriptor(
         Type.VOID_TYPE,
         new Type[]{
            Type.getType(double[].class),
            Type.getType(int[].class),
            Type.getType(int[].class),
            Type.getType(int[].class),
            Type.getType(EvalType.class),
            Type.getType(ArrayCache.class)
         }
      );
      public final ClassWriter classWriter;
      public final String className;
      public final String classDesc;
      private int methodIdx = 0;
      private final Object2ReferenceOpenHashMap<AstNode, String> singleMethods = new Object2ReferenceOpenHashMap();
      private final Object2ReferenceOpenHashMap<AstNode, String> multiMethods = new Object2ReferenceOpenHashMap();
      private final Object2ReferenceOpenHashMap<CubicSpline<Coordinate>, String> splineMethods = new Object2ReferenceOpenHashMap();
      private final Object2ReferenceOpenHashMap<CubicSpline<Coordinate>, String> splineMethodsCache1 = new Object2ReferenceOpenHashMap();
      private final ObjectOpenHashSet<String> postProcessMethods = new ObjectOpenHashSet();
      private final Reference2ObjectOpenHashMap<Object, BytecodeGen.Context.FieldRecord> args = new Reference2ObjectOpenHashMap();

      public Context(ClassWriter classWriter, String className) {
         this.classWriter = Objects.requireNonNull(classWriter);
         this.className = Objects.requireNonNull(className);
         this.classDesc = String.format("L%s;", this.className);
      }

      public String nextMethodName() {
         return String.format("method_%d", this.methodIdx++);
      }

      public String nextMethodName(String suffix) {
         return String.format("method_%d_%s", this.methodIdx++, suffix);
      }

      public String nextMethodName(AstNode node) {
         StringBuilder b = new StringBuilder();
         b.append(node.getClass().getSimpleName());
         if (node instanceof CacheLikeNode cacheLikeNode && cacheLikeNode.getCacheLike() instanceof Marker wrapping) {
            b.append('_').append(wrapping.type().getSerializedName());
         }

         return this.nextMethodName(b.toString());
      }

      public ValuesMethodDefD newSingleMethod(AstNode node) {
         if (node instanceof ConstantNode constantNode) {
            return new ValuesMethodDefD(constantNode.getValue());
         } else {
            String generated = this.newSingleMethodUnoptimized(node);
            return new ValuesMethodDefD(generated);
         }
      }

      public String newSingleMethodUnoptimized(AstNode node) {
         return (String)this.singleMethods
            .computeIfAbsent(
               node,
               node1 -> this.newSingleMethod(
                  (adapter, localVarConsumer) -> BytecodeGenRegistry.doBytecodeGenSingle(node1, this, adapter, localVarConsumer), this.nextMethodName(node)
               )
            );
      }

      private String newSingleMethod(BiConsumer<InstructionAdapter, BytecodeGen.Context.LocalVarConsumer> generator) {
         return this.newSingleMethod(generator, this.nextMethodName());
      }

      private String newSingleMethod(BiConsumer<InstructionAdapter, BytecodeGen.Context.LocalVarConsumer> generator, String name) {
         this.newSingleMethod0(generator, name, false);
         return name;
      }

      private void newSingleMethod0(BiConsumer<InstructionAdapter, BytecodeGen.Context.LocalVarConsumer> generator, String name, boolean isPublic) {
         InstructionAdapter adapter = new InstructionAdapter(
            new AnalyzerAdapter(
               this.className, (isPublic ? 1 : 2) | 16, name, SINGLE_DESC, this.classWriter.visitMethod((isPublic ? 1 : 2) | 16, name, SINGLE_DESC, null, null)
            )
         );
         List<IntObjectPair<Pair<String, String>>> extraLocals = new ArrayList<>();
         Label start = new Label();
         Label end = new Label();
         adapter.visitLabel(start);
         generator.accept(adapter, (localName, localDesc) -> {
            int ordinal = extraLocals.size() + 5;
            extraLocals.add(IntObjectPair.of(ordinal, Pair.of(localName, localDesc)));
            return ordinal;
         });
         adapter.visitLabel(end);
         adapter.visitLocalVariable("this", this.classDesc, null, start, end, 0);
         adapter.visitLocalVariable("x", Type.INT_TYPE.getDescriptor(), null, start, end, 1);
         adapter.visitLocalVariable("y", Type.INT_TYPE.getDescriptor(), null, start, end, 2);
         adapter.visitLocalVariable("z", Type.INT_TYPE.getDescriptor(), null, start, end, 3);
         adapter.visitLocalVariable("evalType", Type.getType(EvalType.class).getDescriptor(), null, start, end, 4);

         for (IntObjectPair<Pair<String, String>> local : extraLocals) {
            adapter.visitLocalVariable((String)((Pair)local.right()).left(), (String)((Pair)local.right()).right(), null, start, end, local.leftInt());
         }

         adapter.visitMaxs(0, 0);
      }

      public ValuesMethodDefD newMultiMethod(AstNode node) {
         if (node instanceof ConstantNode constantNode) {
            return new ValuesMethodDefD(constantNode.getValue());
         } else {
            String generated = this.newMultiMethodUnoptimized(node);
            return new ValuesMethodDefD(generated);
         }
      }

      public String newMultiMethodUnoptimized(AstNode node) {
         return (String)this.multiMethods
            .computeIfAbsent(
               node,
               node1 -> this.newMultiMethod(
                  (adapter, localVarConsumer) -> BytecodeGenRegistry.doBytecodeGenMulti(node1, this, adapter, localVarConsumer), this.nextMethodName(node)
               )
            );
      }

      private String newMultiMethod(BiConsumer<InstructionAdapter, BytecodeGen.Context.LocalVarConsumer> generator) {
         return this.newMultiMethod(generator, this.nextMethodName());
      }

      private String newMultiMethod(BiConsumer<InstructionAdapter, BytecodeGen.Context.LocalVarConsumer> generator, String name) {
         this.newMultiMethod0(generator, name, false);
         return name;
      }

      private void newMultiMethod0(BiConsumer<InstructionAdapter, BytecodeGen.Context.LocalVarConsumer> generator, String name, boolean isPublic) {
         InstructionAdapter adapter = new InstructionAdapter(
            new AnalyzerAdapter(
               this.className, (isPublic ? 1 : 2) | 16, name, MULTI_DESC, this.classWriter.visitMethod((isPublic ? 1 : 2) | 16, name, MULTI_DESC, null, null)
            )
         );
         List<IntObjectPair<Pair<String, String>>> extraLocals = new ArrayList<>();
         Label start = new Label();
         Label end = new Label();
         adapter.visitLabel(start);
         generator.accept(adapter, (localName, localDesc) -> {
            int ordinal = extraLocals.size() + 7;
            extraLocals.add(IntObjectPair.of(ordinal, Pair.of(localName, localDesc)));
            return ordinal;
         });
         adapter.visitLabel(end);
         adapter.visitLocalVariable("this", this.classDesc, null, start, end, 0);
         adapter.visitLocalVariable("res", Type.getType(double[].class).getDescriptor(), null, start, end, 1);
         adapter.visitLocalVariable("x", Type.getType(double[].class).getDescriptor(), null, start, end, 2);
         adapter.visitLocalVariable("y", Type.getType(double[].class).getDescriptor(), null, start, end, 3);
         adapter.visitLocalVariable("z", Type.getType(double[].class).getDescriptor(), null, start, end, 4);
         adapter.visitLocalVariable("evalType", Type.getType(EvalType.class).getDescriptor(), null, start, end, 5);
         adapter.visitLocalVariable("arrayCache", Type.getType(ArrayCache.class).getDescriptor(), null, start, end, 6);

         for (IntObjectPair<Pair<String, String>> local : extraLocals) {
            adapter.visitLocalVariable((String)((Pair)local.right()).left(), (String)((Pair)local.right()).right(), null, start, end, local.leftInt());
         }

         adapter.visitMaxs(0, 0);
      }

      public String getCachedSplineMethod(CubicSpline<Coordinate> spline, boolean cache1) {
         return (String)(cache1 ? this.splineMethodsCache1 : this.splineMethods).get(spline);
      }

      public void cacheSplineMethod(CubicSpline<Coordinate> spline, String method, boolean cache1) {
         (cache1 ? this.splineMethodsCache1 : this.splineMethods).put(spline, method);
      }

      public void callDelegateSingle(InstructionAdapter m, ValuesMethodDefD target) {
         if (target.isConst()) {
            m.dconst(target.constValue());
         } else {
            m.load(0, InstructionAdapter.OBJECT_TYPE);
            m.load(1, Type.INT_TYPE);
            m.load(2, Type.INT_TYPE);
            m.load(3, Type.INT_TYPE);
            m.load(4, InstructionAdapter.OBJECT_TYPE);
            m.invokevirtual(this.className, target.generatedMethod(), SINGLE_DESC, false);
         }
      }

      public void callDelegateSingleFromMulti(InstructionAdapter m, ValuesMethodDefD target, int indexLocal) {
         if (target.isConst()) {
            m.dconst(target.constValue());
         } else {
            m.load(0, InstructionAdapter.OBJECT_TYPE);
            m.load(2, InstructionAdapter.OBJECT_TYPE);
            m.load(indexLocal, Type.INT_TYPE);
            m.aload(Type.INT_TYPE);
            m.load(3, InstructionAdapter.OBJECT_TYPE);
            m.load(indexLocal, Type.INT_TYPE);
            m.aload(Type.INT_TYPE);
            m.load(4, InstructionAdapter.OBJECT_TYPE);
            m.load(indexLocal, Type.INT_TYPE);
            m.aload(Type.INT_TYPE);
            m.load(5, InstructionAdapter.OBJECT_TYPE);
            m.invokevirtual(this.className, target.generatedMethod(), SINGLE_DESC, false);
         }
      }

      public void callDelegateMulti(InstructionAdapter m, ValuesMethodDefD target) {
         this.callDelegateMulti(m, target, 1);
      }

      public void callDelegateMulti(InstructionAdapter m, ValuesMethodDefD target, int arrayLocalIndex) {
         if (target.isConst()) {
            m.load(arrayLocalIndex, InstructionAdapter.OBJECT_TYPE);
            m.dconst(target.constValue());
            m.invokestatic(
               Type.getInternalName(Arrays.class),
               "fill",
               Type.getMethodDescriptor(Type.VOID_TYPE, new Type[]{Type.getType(double[].class), Type.DOUBLE_TYPE}),
               false
            );
         } else {
            m.load(0, InstructionAdapter.OBJECT_TYPE);
            m.load(arrayLocalIndex, InstructionAdapter.OBJECT_TYPE);
            m.load(2, InstructionAdapter.OBJECT_TYPE);
            m.load(3, InstructionAdapter.OBJECT_TYPE);
            m.load(4, InstructionAdapter.OBJECT_TYPE);
            m.load(5, InstructionAdapter.OBJECT_TYPE);
            m.load(6, InstructionAdapter.OBJECT_TYPE);
            m.invokevirtual(this.className, target.generatedMethod(), MULTI_DESC, false);
         }
      }

      public <T> String newField(Class<T> type, T data) {
         BytecodeGen.Context.FieldRecord existing = (BytecodeGen.Context.FieldRecord)this.args.get(data);
         if (existing != null) {
            return existing.name();
         }

         int size = this.args.size();
         String name = String.format("field_%d", size);
         this.classWriter.visitField(2, name, Type.getDescriptor(type), null, null);
         this.args.put(data, new BytecodeGen.Context.FieldRecord(name, size, type));
         return name;
      }

      public void doCountedLoop(InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer, IntConsumer bodyGenerator) {
         int loopIdx = localVarConsumer.createLocalVariable("loopIdx", Type.INT_TYPE.getDescriptor());
         m.iconst(0);
         m.store(loopIdx, Type.INT_TYPE);
         Label start = new Label();
         Label end = new Label();
         m.visitLabel(start);
         m.load(loopIdx, Type.INT_TYPE);
         m.load(1, InstructionAdapter.OBJECT_TYPE);
         m.arraylength();
         m.ificmpge(end);
         bodyGenerator.accept(loopIdx);
         m.iinc(loopIdx, 1);
         m.goTo(start);
         m.visitLabel(end);
      }

      public void delegateAllToSingle(InstructionAdapter m, BytecodeGen.Context.LocalVarConsumer localVarConsumer, AstNode current) {
         ValuesMethodDefD singleMethod = this.newSingleMethod(current);
         this.doCountedLoop(m, localVarConsumer, idx -> {
            m.load(1, InstructionAdapter.OBJECT_TYPE);
            m.load(idx, Type.INT_TYPE);
            this.callDelegateSingleFromMulti(m, singleMethod, idx);
            m.astore(Type.DOUBLE_TYPE);
         });
      }

      public void genPostprocessingMethod(String name, Consumer<InstructionAdapter> generator) {
         if (!this.postProcessMethods.contains(name)) {
            InstructionAdapter adapter = new InstructionAdapter(
               new AnalyzerAdapter(this.className, 18, name, "()V", this.classWriter.visitMethod(18, name, "()V", null, null))
            );
            Label start = new Label();
            Label end = new Label();
            adapter.visitLabel(start);
            generator.accept(adapter);
            adapter.visitLabel(end);
            adapter.visitMaxs(0, 0);
            adapter.visitLocalVariable("this", this.classDesc, null, start, end, 0);
            this.postProcessMethods.add(name);
         }
      }

      private record FieldRecord(String name, int ordinal, Class<?> type) {
      }

      public interface LocalVarConsumer {
         int createLocalVariable(String var1, String var2);
      }
   }

   @FunctionalInterface
   public interface EvalMultiInterface {
      void evalMulti(double[] var1, int[] var2, int[] var3, int[] var4, EvalType var5);
   }

   @FunctionalInterface
   public interface EvalSingleInterface {
      double evalSingle(int var1, int var2, int var3, EvalType var4);
   }
}
