package io.github.josseboxnice.zombieArenaPlugin.commands;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import org.bukkit.plugin.java.JavaPlugin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import org.bukkit.GameMode;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import io.github.josseboxnice.zombieArenaPlugin.RoleSwitcherManager;
import io.papermc.paper.command.brigadier.BasicCommand;

public class PlayerCommand implements BasicCommand {
  private final JavaPlugin plugin;

  public PlayerCommand(JavaPlugin plugin) {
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

    if (currentState.equals("player")) {
      player.sendRichMessage("<red>Can't change from player -> player!");
      return;
    }

    RoleSwitcherManager.saveState(player, "admin", plugin);
    RoleSwitcherManager.loadState(player, "player", plugin);
    player.setGameMode(GameMode.ADVENTURE);
    player.sendRichMessage("<green>Successfully changed role to player!");
  }

  @Override
  public boolean canUse(final CommandSender sender) {
    if (sender.isOp()) {
      return true;
    }
    return false;
  }
}
