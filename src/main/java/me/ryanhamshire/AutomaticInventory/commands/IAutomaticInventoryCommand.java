package me.ryanhamshire.AutomaticInventory.commands;

import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import org.bukkit.entity.Player;

public interface IAutomaticInventoryCommand {
	boolean execute(Player player, PlayerConfig playerConfig, String[] args);
}
