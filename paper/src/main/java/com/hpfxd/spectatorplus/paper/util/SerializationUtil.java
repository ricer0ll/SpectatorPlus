package com.hpfxd.spectatorplus.paper.util;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * Wire format helpers. These must stay byte-compatible with {@code CustomPacketCodecs} and the packet classes in the
 * Fabric module ({@code com.hpfxd.spectatorplus.fabric.sync}).
 */
public final class SerializationUtil {
    private SerializationUtil() {
    }

    public static UUID readUuid(ByteArrayDataInput buf) {
        return new UUID(buf.readLong(), buf.readLong());
    }

    public static void writeUuid(ByteArrayDataOutput out, UUID uuid) {
        out.writeLong(uuid.getMostSignificantBits());
        out.writeLong(uuid.getLeastSignificantBits());
    }

    /**
     * Matches {@code CustomPacketCodecs.writeItems}: an int length, then for each slot a boolean "present" flag
     * followed by the item if present.
     */
    public static void writeItems(ByteArrayDataOutput buf, ItemStack[] items) {
        buf.writeInt(items.length);

        for (final ItemStack item : items) {
            buf.writeBoolean(item != null);

            if (item != null) {
                writeItem(buf, item);
            }
        }
    }

    /**
     * Matches {@code CustomPacketCodecs.writeItem}, which uses {@code ItemStack.OPTIONAL_STREAM_CODEC}: a VarInt count
     * (0 for an empty stack), then the item registry id and the data component patch.
     */
    public static void writeItem(ByteArrayDataOutput buf, ItemStack item) {
        final ByteBuf nettyBuf = Unpooled.buffer();
        try {
            final RegistryFriendlyByteBuf registryBuf = new RegistryFriendlyByteBuf(nettyBuf, MinecraftServer.getServer().registryAccess());
            net.minecraft.world.item.ItemStack.OPTIONAL_STREAM_CODEC.encode(registryBuf, CraftItemStack.unwrap(item));

            buf.write(ByteBufUtil.getBytes(nettyBuf));
        } finally {
            nettyBuf.release();
        }
    }
}
