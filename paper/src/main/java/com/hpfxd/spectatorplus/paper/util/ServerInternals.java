package com.hpfxd.spectatorplus.paper.util;

import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;

import java.util.List;

/**
 * Access to server internals that the Bukkit/Paper API does not expose.
 * <p>
 * These are compiled directly against the Mojang-named server classes via paperweight-userdev, so a missing or
 * renamed member is a compile error rather than a runtime failure.
 */
public final class ServerInternals {
    private ServerInternals() {
    }

    private static ServerGamePacketListenerImpl connection(Player player) {
        return ((CraftPlayer) player).getHandle().connection;
    }

    /**
     * Move the player to the location without calling {@link org.bukkit.event.player.PlayerTeleportEvent} or
     * touching their spectator target.
     */
    public static void directTeleport(Player player, Location location) {
        connection(player).internalTeleport(location);
    }

    public static void sendCameraPacket(Player player, Entity target) {
        connection(player).send(new ClientboundSetCameraPacket(((CraftEntity) target).getHandle()));
    }

    private static AbstractContainerMenu getContainerMenu(InventoryView view) {
        if (view instanceof final CraftInventoryView<?, ?> craftView) {
            return craftView.getHandle();
        }

        // Views for plugin-created inventories are anonymous CraftAbstractInventoryViews owned by a CraftContainer,
        // with no reference back to it. Use the viewer's open menu, provided it is actually this view's menu.
        final AbstractContainerMenu menu = ((CraftHumanEntity) view.getPlayer()).getHandle().containerMenu;
        if (menu.getBukkitView() == view) {
            return menu;
        }

        throw new IllegalArgumentException("Could not find the container menu for " + view.getClass().getName());
    }

    /**
     * Retrieve the values of all {@link InventoryView.Property}s that are applicable to an {@link InventoryView}.
     * <p>
     * This is needed as Bukkit does not have a way to get properties, only set them
     * (via {@link InventoryView#setProperty(InventoryView.Property, int)}).
     */
    @SuppressWarnings({"removal", "UnstableApiUsage"})
    public static Object2IntMap<InventoryView.Property> getContainerProperties(InventoryView view) {
        // CraftContainer shares its delegate's dataSlots list, so this works for plugin-created inventories too.
        final List<DataSlot> dataSlots = getContainerMenu(view).dataSlots;

        final Object2IntMap<InventoryView.Property> resultMap = new Object2IntArrayMap<>();

        for (final InventoryView.Property property : InventoryView.Property.values()) {
            if (property.getType() != view.getType()) {
                // property does not apply to this InventoryType, so trying to set it won't work
                continue;
            }

            final int propertyId = property.getId();

            if (dataSlots.size() <= propertyId) {
                // list is too small to contain this property
                continue;
            }

            resultMap.put(property, dataSlots.get(propertyId).get());
        }

        return resultMap;
    }
}
