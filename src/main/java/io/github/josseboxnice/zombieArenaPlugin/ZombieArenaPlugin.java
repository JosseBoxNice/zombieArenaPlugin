package io.github.josseboxnice.zombieArenaPlugin;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType.SlotType;
import org.bukkit.plugin.java.JavaPlugin;

import io.github.josseboxnice.zombieArenaPlugin.commands.AdminCommand;
import io.github.josseboxnice.zombieArenaPlugin.commands.PlayerCommand;
import net.kyori.adventure.text.Component;

public final class ZombieArenaPlugin extends JavaPlugin implements Listener {
  @Override
  public void onEnable() {
    saveDefaultConfig();

    this.registerCommand("player", new PlayerCommand(this));
    this.registerCommand("admin", new AdminCommand(this));

    Bukkit.getPluginManager().registerEvents(this, this);
  }

  @EventHandler
  public void onInventoryClick(InventoryClickEvent event) {
    if (this.getConfig().getBoolean("allowDroppingItems")) {
      return;
    }

    if (event.getSlotType() == SlotType.OUTSIDE) {
      event.setCancelled(true);
    }
  }

  @EventHandler
  public void onPlayerDropItem(PlayerDropItemEvent event) {
    if (this.getConfig().getBoolean("allowDroppingItems")) {
      return;
    }

    event.setCancelled(true);
  }

  @EventHandler
  public void onInteract(PlayerInteractEvent event) {
    if (Bukkit.getPluginManager().isPluginEnabled("BiggerEnderChest")) {
      return;
    }

    if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
      if (event.getClickedBlock().getType() == Material.ENDER_CHEST) {
        Player player = event.getPlayer();

        // Cancel vanilla interaction
        event.setCancelled(true);

        // Determine size based on config
        int rows = 3; // Default
        if (this.getConfig().getBoolean("biggerEChest"))
          rows = 6;

        // Create custom inventory
        Inventory chest = Bukkit.createInventory(null, rows * 9, Component.text("Ender Chest"));

        // Load and set items from storage
        List<?> eChestContents = RoleSwitcherManager.getEChestContents(player, this);
        chest.setContents(eChestContents.toArray(new ItemStack[0]));

        // Open the custom GUI
        player.openInventory(chest);
      }
    }
  }

  @EventHandler
  public void onInventoryClose(InventoryCloseEvent event) {
    if (Bukkit.getPluginManager().isPluginEnabled("BiggerEnderChest")) {
      return;
    }

    if (event.getView().title().equals(Component.text("Ender Chest"))) {

      RoleSwitcherManager.saveEChest(event.getInventory(), event.getPlayer(), this);
    }
  }
}
