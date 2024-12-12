package me.ryanhamshire.AutomaticInventory.commands;

import me.ryanhamshire.AutomaticInventory.AutomaticInventory;
import me.ryanhamshire.AutomaticInventory.configuration.Features;
import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import me.ryanhamshire.AutomaticInventory.messaging.Messages;
import me.ryanhamshire.AutomaticInventory.utilities.Chat;
import me.ryanhamshire.AutomaticInventory.utilities.Level;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AutoSortCommand extends AutomaticInventoryCommand {
	@Override
	public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
		if (!(sender instanceof Player player)) {
			return true;
		}

		var playerConfig = PlayerConfig.fromPlayer(player);

		// Guard to prevent out of index error
		if (args.length < 1) {
			Chat.sendMessage(player, ChatColor.GOLD, "Usage: /autosort [chest|inv]");
			return false;
		}

		var optionName = args[0].toLowerCase();
		if (optionName.startsWith("chest")) {
			if (!AutomaticInventory.hasPermission(Features.SortChests, player)) {
				Chat.sendMessage(player, Level.Error, Messages.NoPermissionForFeature);
				return true;
			}

			playerConfig.setSortChests(!playerConfig.isSortChests());

			if (playerConfig.isSortChests()) {
				Chat.sendMessage(player, Level.Success, Messages.ChestSortEnabled);
			} else {
				Chat.sendMessage(player, Level.Success, Messages.ChestSortDisabled);
			}

			return true;
		} else if (optionName.startsWith("inv")) {
			if (!AutomaticInventory.hasPermission(Features.SortInventory, player)) {
				Chat.sendMessage(player, Level.Error, Messages.NoPermissionForFeature);
				return true;
			}

			playerConfig.setSortInventory(!playerConfig.isSortInventory());

			if (playerConfig.isSortInventory()) {
				Chat.sendMessage(player, Level.Success, Messages.InventorySortEnabled);
			} else {
				Chat.sendMessage(player, Level.Success, Messages.InventorySortDisabled);
			}

			return true;
		} else {
			Chat.sendMessage(player, Level.Error, Messages.AutoSortHelp);
			return false;
		}
	}

	@Nullable
	@Override
	public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
		if (args.length != 1) {
			return Collections.emptyList();
		}

		var commands = new ArrayList<String>();
		commands.add("chest");
		commands.add("inventory");

		return commands;
	}
}
