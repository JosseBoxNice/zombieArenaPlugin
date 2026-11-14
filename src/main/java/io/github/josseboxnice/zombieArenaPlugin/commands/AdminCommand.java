package io.github.josseboxnice.zombieArenaPlugin.commands;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import org.bukkit.plugin.java.JavaPlugin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import io.github.josseboxnice.zombieArenaPlugin.RoleSwitcherManager;
import io.papermc.paper.command.brigadier.BasicCommand;

public class AdminCommand implements BasicCommand {
  private final JavaPlugin plugin;

  public AdminCommand(JavaPlugin plugin) {
    this.plugin = plugin;
  }

  @Override
  public void execute(final CommandSourceStack source, final String[] args) {
    CommandSender sender = source.getSender();

    Player player = null;
    try {
      player = source.getPlayerOrThrow();
    } catch (CommandSyntaxException e) {
      sender.sendPlainMessage("Only players can use this command");
      return;
    }

    String currentState = RoleSwitcherManager.getState(player, plugin);

    if (currentState.equals("admin")) {
      player.sendRichMessage("<red>Can't change from admin -> amin!");
      return;
    }

    RoleSwitcherManager.saveState(player, "player", plugin);
    RoleSwitcherManager.loadState(player, "admin", plugin);
    player.setGameMode(GameMode.ADVENTURE);
    player.sendRichMessage("<green>Successfully changed role to admin!");
  }

  @Override
  public boolean canUse(final CommandSender sender) {
    if (sender.isOp()) {
      return true;
    }
    return false;
  }
}
