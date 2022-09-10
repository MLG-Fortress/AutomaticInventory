package me.ryanhamshire.AutomaticInventory.commands;

import me.ryanhamshire.AutomaticInventory.*;
import me.ryanhamshire.AutomaticInventory.configuration.Features;
import me.ryanhamshire.AutomaticInventory.configuration.PlayerConfig;
import me.ryanhamshire.AutomaticInventory.messaging.Messages;
import me.ryanhamshire.AutomaticInventory.utilities.Chat;
import me.ryanhamshire.AutomaticInventory.utilities.Level;
import org.bukkit.entity.Player;

public class AutoRefillCommand implements IAutomaticInventoryCommand {
	public boolean execute(Player player, PlayerConfig playerConfig, String[] args) {
		if (!AutomaticInventory.hasPermission(Features.RefillStacks, player)) {
			Chat.sendMessage(player, Level.Error, Messages.NoPermissionForFeature);
			return true;
		}

		if (args.length < 1) {
			Chat.sendMessage(player, Level.Instr, Messages.AutoRefillHelp);
			return true;
		}

		var optionName = args[0].toLowerCase();
		if (optionName.startsWith("toggle")) {
			playerConfig.setAutoRefillEnabled(!playerConfig.isAutoRefillEnabled());

			if (playerConfig.isAutoRefillEnabled()) {
				Chat.sendMessage(player, Level.Success, Messages.AutoRefillEnabled);
			} else {
				Chat.sendMessage(player, Level.Success, Messages.AutoRefillDisabled);
			}
		} else if (optionName.startsWith("enable")) {
			playerConfig.setAutoRefillEnabled(true);
			Chat.sendMessage(player, Level.Success, Messages.AutoRefillEnabled);
		} else if (optionName.startsWith("disable")) {
			playerConfig.setAutoRefillEnabled(false);
			Chat.sendMessage(player, Level.Success, Messages.AutoRefillDisabled);
		} else {
			Chat.sendMessage(player, Level.Error, Messages.AutoRefillHelp);
			return true;
		}

		AutomaticInventory.instance.DeliverTutorialHyperlink(player);

		return true;
	}
}
