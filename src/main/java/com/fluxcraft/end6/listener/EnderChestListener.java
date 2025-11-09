package com.fluxcraft.end6.listener;

import com.fluxcraft.end6.util.NBTUtils;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;

public class EnderChestListener implements Listener {

    private static final int EXTENDED_SIZE = 54; // 6行
    private static final int VANILLA_SIZE = 27; // 3行
    private static final String SUPER_ENDER_CHEST_TITLE = "超级末影箱";

    private final NamespacedKey extendedItemsKey;

    public EnderChestListener() {
        this.extendedItemsKey = new NamespacedKey("end6", "extended_ender_items");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.ENDER_CHEST) return;

        Player player = event.getPlayer();
        if (player.isSneaking()) return;

        event.setCancelled(true);

        ItemStack[] extendedItems = getExtendedItems(player);

        Inventory superEnderChest = createSuperEnderChest(player.getEnderChest(), extendedItems);

        player.openInventory(superEnderChest);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (event.getInventory().getType() != InventoryType.CHEST) return;
        if (!event.getView().getTitle().equals(SUPER_ENDER_CHEST_TITLE)) return;

        ItemStack[] allContents = event.getInventory().getContents();

        ItemStack[] vanillaContents = new ItemStack[VANILLA_SIZE];
        ItemStack[] extendedContents = new ItemStack[EXTENDED_SIZE - VANILLA_SIZE];

        for (int i = 0; i < VANILLA_SIZE; i++) {
            if (i < allContents.length) {
                vanillaContents[i] = allContents[i];
            } else {
                vanillaContents[i] = null;
            }
        }

        for (int i = 0; i < extendedContents.length; i++) {
            int sourceIndex = VANILLA_SIZE + i;
            if (sourceIndex < allContents.length && allContents[sourceIndex] != null) {
                extendedContents[i] = allContents[sourceIndex];
            } else {
                extendedContents[i] = null;
            }
        }

        player.getEnderChest().setContents(vanillaContents);

        saveExtendedItems(player, extendedContents);
    }

    private Inventory createSuperEnderChest(Inventory vanillaEnderChest, ItemStack[] extendedItems) {
        Inventory superEnderChest = org.bukkit.Bukkit.createInventory(
                vanillaEnderChest.getHolder(),
                EXTENDED_SIZE,
                SUPER_ENDER_CHEST_TITLE
        );

        ItemStack[] vanillaContents = vanillaEnderChest.getContents();
        for (int i = 0; i < Math.min(vanillaContents.length, VANILLA_SIZE); i++) {
            superEnderChest.setItem(i, vanillaContents[i]);
        }

        for (int i = 0; i < extendedItems.length; i++) {
            superEnderChest.setItem(VANILLA_SIZE + i, extendedItems[i]);
        }

        return superEnderChest;
    }

    private ItemStack[] getExtendedItems(Player player) {
        PersistentDataContainer pdc = player.getPersistentDataContainer();
        if (pdc.has(extendedItemsKey, NBTUtils.ITEM_STACK_ARRAY)) {
            ItemStack[] items = pdc.get(extendedItemsKey, NBTUtils.ITEM_STACK_ARRAY);
            if (items != null && items.length == EXTENDED_SIZE - VANILLA_SIZE) {
                return items;
            }
        }
        return new ItemStack[EXTENDED_SIZE - VANILLA_SIZE];
    }

    private void saveExtendedItems(Player player, ItemStack[] extendedItems) {
        PersistentDataContainer pdc = player.getPersistentDataContainer();
        pdc.set(extendedItemsKey, NBTUtils.ITEM_STACK_ARRAY, extendedItems);
    }
}