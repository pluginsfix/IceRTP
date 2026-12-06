package pluginsfix.icertp.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import pluginsfix.icertp.gui.RtpMenu;
import pluginsfix.icertp.text.Messages;

import java.util.Collections;
import java.util.List;

public final class RtpCommand implements CommandExecutor, TabCompleter {
    private final RtpMenu menu;
    private final Messages messages;

    public RtpCommand(RtpMenu menu, Messages messages) {
        this.menu = menu;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("icertp.use")) {
            messages.send(sender, "command.no-permission");
            return true;
        }
        if (!(sender instanceof Player player)) {
            messages.send(sender, "command.player-only");
            return true;
        }
        menu.open(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        return Collections.emptyList();
    }
}
