package io.github.josseboxnice.zombieArenaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class RoleSwitcherManager {
  public static void loadState(Player player, String role, JavaPlugin plugin) {
    File playerFile = getPlayerFile(player, plugin);

    YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

    if (!config.contains("roles." + role)) {
      saveState(player, role, plugin);
    }
    List<?> items = config.getList("roles." + role + ".invContents");

    ItemStack[] invContents = items.toArray(new ItemStack[0]);

    player.getInventory().setContents(invContents);
    player.setLevel(config.getInt("roles." + role + ".XPLevel"));

    if (role.equals("admin")) {
      config.set("state", "admin");
    } else {
      config.set("state", "player");
    }

    try {
      config.save(playerFile);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static void saveState(Player player, String role, JavaPlugin plugin) {
    File playerFile = getPlayerFile(player, plugin);

    YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

    List<?> invContents = Arrays.asList(player.getInventory().getContents());
    int XPLevel = player.getLevel();

    config.set("roles." + role + ".invContents", invContents);
    config.set("roles." + role + ".XPLevel", XPLevel);

    try {
      config.save(playerFile);
    } catch (IOException e) {
      e.printStackTrace();
      return;
    }

    if (role.equals("admin")) {
      player.sendRichMessage("<green>Admin state saved succesfully!");
    } else {
      player.sendRichMessage("<green>Player state saved succesfully!");
    }
  }

  public static String getState(Player player, JavaPlugin plugin) {
    File playerFile = getPlayerFile(player, plugin);

    YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

    if (!config.contains("state")) {
      config.set("state", "player");
    }

    return config.getString("state");
  }

  public static List<?> getEChestContents(Player player, JavaPlugin plugin) {
    File playerFile = getPlayerFile(player, plugin);

    YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

    String role = getState(player, plugin);

    // TÄMÄ NEEKERI EI TOIMI (toimii nytten) melkein
    if (!config.contains("roles." + role + ".eChestContents")) {
      List<ItemStack> eChestContents = Arrays.asList(player.getEnderChest().getContents());

      config.set("roles." + role + ".eChestContents", eChestContents);

      try {
        config.save(playerFile);
      } catch (IOException e) {
        e.printStackTrace();
      }

      return eChestContents;
    }

    // roles:
    // player:
    // eChestContents:
    // ItmeStack[]
    // ...
    // ...
    return config.getList("roles." + role + ".eChestContents");
  }

  public static void saveEChest(Inventory inv, HumanEntity entity, JavaPlugin plugin) {
    if (entity instanceof Player) {
      Player player = (Player) entity;

      File playerFile = getPlayerFile(player, plugin);

      YamlConfiguration config = YamlConfiguration.loadConfiguration(playerFile);

      String role = getState(player, plugin);

      config.set("roles." + role + ".eChestContents", inv.getContents());

      try {
        config.save(playerFile);
        player.sendRichMessage("<green>Ender Chest saved succesfully!");
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
  }

  public static File getPlayerFile(Player player, JavaPlugin plugin) {
    File folder = new File(plugin.getDataFolder(), "players");

    if (!folder.exists()) {
      folder.mkdirs();
    }

    File file = new File(folder, player.getUniqueId() + ".yml");

    if (!file.exists()) {
      try {
        file.createNewFile();
      } catch (IOException e) {
        e.printStackTrace();
      }
    }

    return file;
  }
}
