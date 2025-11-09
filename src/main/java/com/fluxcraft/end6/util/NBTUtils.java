package com.fluxcraft.end6.util;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataAdapterContext;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.jetbrains.annotations.NotNull;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class NBTUtils {

    public static final PersistentDataType<byte[], ItemStack[]> ITEM_STACK_ARRAY = new PersistentDataType<byte[], ItemStack[]>() {
        @Override
        public @NotNull Class<byte[]> getPrimitiveType() {
            return byte[].class;
        }

        @Override
        public @NotNull Class<ItemStack[]> getComplexType() {
            return ItemStack[].class;
        }

        @Override
        public byte @NotNull [] toPrimitive(ItemStack[] items, @NotNull PersistentDataAdapterContext context) {
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                 BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {

                if (items == null) {
                    dataOutput.writeInt(0);
                } else {
                    dataOutput.writeInt(items.length);
                    for (ItemStack item : items) {
                        dataOutput.writeObject(item);
                    }
                }

                return outputStream.toByteArray();
            } catch (IOException e) {
                Bukkit.getLogger().severe("Failed to serialize item array: " + e.getMessage());
                return new byte[0];
            }
        }

        @Override
        public ItemStack @NotNull [] fromPrimitive(byte @NotNull [] primitive, @NotNull PersistentDataAdapterContext context) {
            if (primitive.length == 0) {
                return new ItemStack[0];
            }

            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(primitive);
                 BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {

                int length = dataInput.readInt();
                ItemStack[] items = new ItemStack[length];
                for (int i = 0; i < length; i++) {
                    items[i] = (ItemStack) dataInput.readObject();
                }

                return items;
            } catch (IOException | ClassNotFoundException e) {
                Bukkit.getLogger().severe("Failed to deserialize item array: " + e.getMessage());
                return new ItemStack[0];
            }
        }
    };
}