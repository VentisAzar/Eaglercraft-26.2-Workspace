package com.ishland.c2me.rewrites.chunk_serializer.common;

import com.ishland.c2me.base.mixin.access.INbtList;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagVisitor;

public class NbtWriterVisitor implements TagVisitor {
   private final NbtWriter writer;

   public NbtWriterVisitor(NbtWriter writer) {
      this.writer = writer;
   }

   public void visitString(StringTag element) {
      this.writer.putStringEntry(NbtWriter.getStringBytes(element.value()));
   }

   public void visitByte(ByteTag element) {
      this.writer.putByteEntry(element.byteValue());
   }

   public void visitShort(ShortTag element) {
      this.writer.putShortEntry(element.shortValue());
   }

   public void visitInt(IntTag element) {
      this.writer.putIntEntry(element.intValue());
   }

   public void visitLong(LongTag element) {
      this.writer.putLongEntry(element.longValue());
   }

   public void visitFloat(FloatTag element) {
      this.writer.putFloatEntry(element.floatValue());
   }

   public void visitDouble(DoubleTag element) {
      this.writer.putDoubleEntry(element.doubleValue());
   }

   public void visitByteArray(ByteArrayTag element) {
      this.writer.putByteArrayEntry(element.getAsByteArray());
   }

   public void visitIntArray(IntArrayTag element) {
      this.writer.putIntArrayEntry(element.getAsIntArray());
   }

   public void visitLongArray(LongArrayTag element) {
      this.writer.putLongArrayEntry(element.getAsLongArray());
   }

   public void visitList(ListTag element) {
      byte serializedType = ((INbtList)element).invokeGetSerializedType();
      this.writer.startFixedListEntry(element.size(), serializedType);
      if (serializedType == 10) {
         for (Tag elementBase : element) {
            if (elementBase instanceof CompoundTag nbtCompound && !needWeaklyTypedWrapper(nbtCompound)) {
               elementBase.accept(this);
            } else {
               this.visit("", elementBase);
               this.writer.finishCompound();
            }
         }
      } else {
         for (Tag elementBase : element) {
            elementBase.accept(this);
         }
      }
   }

   public void visitCompound(CompoundTag compound) {
      for (String name : compound.keySet()) {
         Tag element = compound.get(name);
         this.visit(name, element);
      }

      this.writer.finishCompound();
   }

   public void visitString(byte[] name, StringTag element) {
      this.writer.putString(name, element.value());
   }

   public void visitString(String name, StringTag element) {
      this.visitString(NbtWriter.getStringBytes(name), element);
   }

   public void visitByte(byte[] name, ByteTag element) {
      this.writer.putByte(name, element.byteValue());
   }

   public void visitByte(String name, ByteTag element) {
      this.visitByte(NbtWriter.getStringBytes(name), element);
   }

   public void visitShort(byte[] name, ShortTag element) {
      this.writer.putShort(name, element.shortValue());
   }

   public void visitShort(String name, ShortTag element) {
      this.visitShort(NbtWriter.getStringBytes(name), element);
   }

   public void visitInt(byte[] name, IntTag element) {
      this.writer.putInt(name, element.intValue());
   }

   public void visitInt(String name, IntTag element) {
      this.visitInt(NbtWriter.getStringBytes(name), element);
   }

   public void visitLong(byte[] name, LongTag element) {
      this.writer.putLong(name, element.longValue());
   }

   public void visitLong(String name, LongTag element) {
      this.visitLong(NbtWriter.getStringBytes(name), element);
   }

   public void visitFloat(byte[] name, FloatTag element) {
      this.writer.putFloat(name, element.floatValue());
   }

   public void visitFloat(String name, FloatTag element) {
      this.visitFloat(NbtWriter.getStringBytes(name), element);
   }

   public void visitDouble(byte[] name, DoubleTag element) {
      this.writer.putDouble(name, element.doubleValue());
   }

   public void visitDouble(String name, DoubleTag element) {
      this.visitDouble(NbtWriter.getStringBytes(name), element);
   }

   public void visitByteArray(byte[] name, ByteArrayTag element) {
      this.writer.putByteArray(name, element.getAsByteArray());
   }

   public void visitByteArray(String name, ByteArrayTag element) {
      this.visitByteArray(NbtWriter.getStringBytes(name), element);
   }

   public void visitIntArray(byte[] name, IntArrayTag element) {
      this.writer.putIntArray(name, element.getAsIntArray());
   }

   public void visitIntArray(String name, IntArrayTag element) {
      this.visitIntArray(NbtWriter.getStringBytes(name), element);
   }

   public void visitLongArray(byte[] name, LongArrayTag element) {
      this.writer.putLongArray(name, element.getAsLongArray());
   }

   public void visitLongArray(String name, LongArrayTag element) {
      this.visitLongArray(NbtWriter.getStringBytes(name), element);
   }

   public void visitList(byte[] name, ListTag element) {
      byte serializedType = ((INbtList)element).invokeGetSerializedType();
      this.writer.startFixedList(name, element.size(), serializedType);
      if (serializedType == 10) {
         for (Tag elementBase : element) {
            if (elementBase instanceof CompoundTag nbtCompound && !needWeaklyTypedWrapper(nbtCompound)) {
               elementBase.accept(this);
            } else {
               this.visit("", elementBase);
               this.writer.finishCompound();
            }
         }
      } else {
         for (Tag elementBase : element) {
            elementBase.accept(this);
         }
      }
   }

   public void visitList(String name, ListTag element) {
      this.visitList(NbtWriter.getStringBytes(name), element);
   }

   public void visitCompound(byte[] name, CompoundTag compound) {
      this.writer.startCompound(name);

      for (String nameBase : compound.keySet()) {
         Tag element = compound.get(nameBase);
         this.visit(nameBase, element);
      }

      this.writer.finishCompound();
   }

   public void visitCompound(String name, CompoundTag compound) {
      this.visitCompound(NbtWriter.getStringBytes(name), compound);
   }

   public void visit(String nameBase, Tag element) {
      switch (element.getId()) {
         case 1:
            this.visitByte(nameBase, (ByteTag)element);
            break;
         case 2:
            this.visitShort(nameBase, (ShortTag)element);
            break;
         case 3:
            this.visitInt(nameBase, (IntTag)element);
            break;
         case 4:
            this.visitLong(nameBase, (LongTag)element);
            break;
         case 5:
            this.visitFloat(nameBase, (FloatTag)element);
            break;
         case 6:
            this.visitDouble(nameBase, (DoubleTag)element);
            break;
         case 7:
            this.visitByteArray(nameBase, (ByteArrayTag)element);
            break;
         case 8:
            this.visitString(nameBase, (StringTag)element);
            break;
         case 9:
            this.visitList(nameBase, (ListTag)element);
            break;
         case 10:
            this.visitCompound(nameBase, (CompoundTag)element);
            break;
         case 11:
            this.visitIntArray(nameBase, (IntArrayTag)element);
            break;
         case 12:
            this.visitLongArray(nameBase, (LongArrayTag)element);
            break;
         default:
            throw new IllegalArgumentException("Unknown NbtElement type: " + element.getId());
      }
   }

   public void visit(byte[] nameBase, Tag element) {
      switch (element.getId()) {
         case 1:
            this.visitByte(nameBase, (ByteTag)element);
            break;
         case 2:
            this.visitShort(nameBase, (ShortTag)element);
            break;
         case 3:
            this.visitInt(nameBase, (IntTag)element);
            break;
         case 4:
            this.visitLong(nameBase, (LongTag)element);
            break;
         case 5:
            this.visitFloat(nameBase, (FloatTag)element);
            break;
         case 6:
            this.visitDouble(nameBase, (DoubleTag)element);
            break;
         case 7:
            this.visitByteArray(nameBase, (ByteArrayTag)element);
            break;
         case 8:
            this.visitString(nameBase, (StringTag)element);
            break;
         case 9:
            this.visitList(nameBase, (ListTag)element);
            break;
         case 10:
            this.visitCompound(nameBase, (CompoundTag)element);
            break;
         case 11:
            this.visitIntArray(nameBase, (IntArrayTag)element);
            break;
         case 12:
            this.visitLongArray(nameBase, (LongArrayTag)element);
            break;
         default:
            throw new IllegalArgumentException("Unknown NbtElement type: " + element.getId());
      }
   }

   public void visitEnd(EndTag element) {
      throw new IllegalArgumentException("Cannot visit null element");
   }

   private static boolean needWeaklyTypedWrapper(CompoundTag nbtCompound) {
      return nbtCompound.size() == 1 && nbtCompound.contains("");
   }
}
