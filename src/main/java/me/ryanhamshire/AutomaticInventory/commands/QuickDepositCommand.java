package me.ryanhamshire.AutomaticInventory.commands;

import me.ryanhamshire.AutomaticInventory.*;
import me.ryanhamshire.AutomaticInventory.configuration.Features;
import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import me.ryanhamshire.AutomaticInventory.messaging.Messages;
import me.ryanhamshire.AutomaticInventory.utilities.*;
import org.bukkit.entity.Player;

import static me.ryanhamshire.AutomaticInventory.AutomaticInventory.hasPermission;

public class QuickDepositCommand implements IAutomaticInventoryCommand {
	public boolean execute(Player player, PlayerConfig playerConfig, String[] args) {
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
		} else if (optionName.startsWith("enable")) {
			playerConfig.setQuickDepositEnabled(true);
			Chat.sendMessage(player, Level.Success, Messages.QuickDepositEnabled);
		} else if (optionName.startsWith("disable")) {
			playerConfig.setQuickDepositEnabled(false);
			Chat.sendMessage(player, Level.Success, Messages.QuickDepositDisabled);
		} else {
			Chat.sendMessage(player, Level.Error, Messages.QuickDepositHelp);
			return true;
		}

		AutomaticInventory.instance.DeliverTutorialHyperlink(player);

		return true;
	}
}
