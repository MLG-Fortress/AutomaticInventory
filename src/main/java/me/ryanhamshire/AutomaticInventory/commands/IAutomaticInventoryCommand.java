package me.ryanhamshire.AutomaticInventory.commands;

import me.ryanhamshire.AutomaticInventory.*;
import org.bukkit.entity.Player;

public interface IAutomaticInventoryCommand {
	boolean execute(Player player, PlayerData playerData, String[] args);
}
