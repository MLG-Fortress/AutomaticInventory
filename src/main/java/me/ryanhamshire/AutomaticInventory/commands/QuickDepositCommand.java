package me.ryanhamshire.AutomaticInventory.commands;

import me.ryanhamshire.AutomaticInventory.configuration.Features;
import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import me.ryanhamshire.AutomaticInventory.messaging.Messages;
import me.ryanhamshire.AutomaticInventory.utilities.Chat;
import me.ryanhamshire.AutomaticInventory.utilities.Level;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static me.ryanhamshire.AutomaticInventory.AutomaticInventory.hasPermission;

public class QuickDepositCommand extends AutomaticInventoryCommand {
	@Override
	public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
		if (!(sender instanceof Player player)) {
			return true;
		}

		var playerConfig = PlayerConfig.fromPlayer(player);

		if (!hasPermission(Features.QuickDeposit, player)) {
			Chat.sendMessage(player, Level.Error, Messages.NoPermissionForFeature);
			return true;
		}

		if (args.length < 1) {
			Chat.sendMessage(player, Level.Instr, Messages.QuickDepositHelp);
			return true;
		}

		var optionName = args[0].toLowerCase();
		if (optionName.startsWith("toggle")) {
			playerConfig.setQuickDepositEnabled(!playerConfig.isQuickDepositEnabled());

			if (playerConfig.isQuickDepositEnabled()) {
				Chat.sendMessage(player, Level.Success, Messages.QuickDepositEnabled);
			} else {
				Chat.sendMessage(player, Level.Success, Messages.QuickDepositDisabled);
			}

			return true;
		} else if (optionName.startsWith("enable")) {
			playerConfig.setQuickDepositEnabled(true);
			Chat.sendMessage(player, Level.Success, Messages.QuickDepositEnabled);
			return true;
		} else if (optionName.startsWith("disable")) {
			playerConfig.setQuickDepositEnabled(false);
			Chat.sendMessage(player, Level.Success, Messages.QuickDepositDisabled);
			return true;
		} else {
			Chat.sendMessage(player, Level.Error, Messages.QuickDepositHelp);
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
		commands.add("toggle");
		commands.add("enable");
		commands.add("disable");

		return commands;
	}
}
