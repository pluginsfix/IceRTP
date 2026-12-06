package pluginsfix.icertp.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import pluginsfix.icertp.IceRTP;
import pluginsfix.icertp.text.Messages;

import java.util.Collections;
import java.util.List;

public final class IceRtpCommand implements CommandExecutor, TabCompleter {
    private final IceRTP plugin;
    private final Messages messages;

    public IceRtpCommand(IceRTP plugin, Messages messages) {
        this.plugin = plugin;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("icertp.admin")) {
            messages.send(sender, "command.no-permission");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPlugin();
            messages.send(sender, "command.reloaded");
            return true;
        }
        messages.send(sender, "command.usage");
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1 && sender.hasPermission("icertp.admin") && "reload".startsWith(args[0].toLowerCase())) {
            return List.of("reload");
        }
        return Collections.emptyList();
    }
}
