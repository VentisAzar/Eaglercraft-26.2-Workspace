package net.fabricmc.fabric.impl.item;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.service.MixinService;

public final class VanillaTooltipProviderOrder {
   private static final List<DataComponentType<?>> VANILLA_ORDER = scrapeVanillaOrder();

   private VanillaTooltipProviderOrder() {
   }

   public static void load() {
   }

   private static List<DataComponentType<?>> scrapeVanillaOrder() {
      try {
         ClassNode itemStackNode = MixinService.getService().getBytecodeProvider().getClassNode(Type.getInternalName(ItemStack.class));
         Type methodDescType = Type.getMethodType(
            Type.VOID_TYPE,
            new Type[]{
               Type.getType(TooltipContext.class),
               Type.getType(TooltipDisplay.class),
               Type.getType(Player.class),
               Type.getType(TooltipFlag.class),
               Type.getType(Consumer.class)
            }
         );
         String methodDesc = methodDescType.getDescriptor();
         String methodName = FabricLoader.getInstance()
            .getMappingResolver()
            .mapMethodName("official", "net.minecraft.world.item.ItemStack", "addDetailsToTooltip", remapMethodDesc(methodDescType).getDescriptor());
         Type appendAttributeModifiersTooltipDescType = Type.getMethodType(
            Type.VOID_TYPE, new Type[]{Type.getType(Consumer.class), Type.getType(TooltipDisplay.class), Type.getType(Player.class)}
         );
         String appendAttributeModifiersTooltipDesc = appendAttributeModifiersTooltipDescType.getDescriptor();
         String appendAttributeModifiersTooltipName = FabricLoader.getInstance()
            .getMappingResolver()
            .mapMethodName(
               "official",
               "net.minecraft.world.item.ItemStack",
               "addAttributeTooltips",
               remapMethodDesc(appendAttributeModifiersTooltipDescType).getDescriptor()
            );
         MethodNode appendTooltipMethod = itemStackNode.methods
            .stream()
            .filter(method -> method.name.equals(methodName) && method.desc.equals(methodDesc))
            .findAny()
            .orElseThrow(() -> new IllegalStateException("No addDetailsToTooltip method in ItemStack"));
         List<DataComponentType<?>> componentTypes = new ArrayList<>();
         Set<String> alreadyAddedComponents = new HashSet<>();
         String owner = Type.getInternalName(DataComponents.class);
         String desc = Type.getDescriptor(DataComponentType.class);

         for (AbstractInsnNode insn : appendTooltipMethod.instructions) {
            if (insn instanceof FieldInsnNode fieldInsn && fieldInsn.getOpcode() == 178 && fieldInsn.owner.equals(owner) && fieldInsn.desc.equals(desc)) {
               String fieldName = fieldInsn.name;
               if (alreadyAddedComponents.add(fieldName)) {
                  componentTypes.add((DataComponentType<?>)DataComponents.class.getField(fieldName).get(null));
               }
            } else if (insn instanceof MethodInsnNode methodInsn
               && methodInsn.name.equals(appendAttributeModifiersTooltipName)
               && methodInsn.desc.equals(appendAttributeModifiersTooltipDesc)
               && methodInsn.owner.equals(Type.getInternalName(ItemStack.class))) {
               componentTypes.add(DataComponents.ATTRIBUTE_MODIFIERS);
            }
         }

         if (componentTypes.isEmpty()) {
            throw new IllegalStateException("Found no component types in appendTooltip method");
         } else {
            return Collections.unmodifiableList(componentTypes);
         }
      } catch (ReflectiveOperationException | IOException e) {
         throw new RuntimeException(e);
      }
   }

   public static List<DataComponentType<?>> getVanillaOrder() {
      return VANILLA_ORDER;
   }

   private static Type remapMethodDesc(Type desc) {
      Type[] args = desc.getArgumentTypes();
      Type[] out = new Type[args.length];

      for (int i = 0; i < args.length; i++) {
         out[i] = unmapObjectOrArrayDesc(args[i]);
      }

      return Type.getMethodType(unmapObjectOrArrayDesc(desc.getReturnType()), out);
   }

   private static Type unmapObjectOrArrayDesc(Type desc) {
      MappingResolver remapper = FabricLoader.getInstance().getMappingResolver();

      return switch (desc.getSort()) {
         case 9 -> {
            Type component = desc.getElementType();
            yield component.getSort() == 10
               ? Type.getType("[".repeat(desc.getDimensions()) + "L" + remapper.unmapClassName("official", component.getClassName()).replace(".", "/") + ";")
               : component;
         }
         case 10 -> Type.getType("L" + remapper.unmapClassName("official", desc.getClassName()).replace(".", "/") + ";");
         default -> desc;
      };
   }
}
