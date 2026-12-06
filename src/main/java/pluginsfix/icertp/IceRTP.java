package pluginsfix.icertp;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.icertp.command.IceRtpCommand;
import pluginsfix.icertp.command.RtpCommand;
import pluginsfix.icertp.config.Settings;
import pluginsfix.icertp.gui.RtpMenu;
import pluginsfix.icertp.teleport.CooldownTracker;
import pluginsfix.icertp.teleport.TeleportService;
import pluginsfix.icertp.text.Messages;

import java.util.concurrent.TimeUnit;

public final class IceRTP extends JavaPlugin {
    private Settings settings;
    private Messages messages;
    private CooldownTracker cooldowns;
    private TeleportService teleportService;
    private RtpMenu rtpMenu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.settings = new Settings(this);
        this.messages = new Messages(this);
        this.cooldowns = new CooldownTracker();
        this.teleportService = new TeleportService(this, settings, messages, cooldowns);
        this.rtpMenu = new RtpMenu(this, settings, messages, cooldowns, teleportService);

        Bukkit.getPluginManager().registerEvents(teleportService, this);
        Bukkit.getPluginManager().registerEvents(rtpMenu, this);

        PluginCommand rtpCmd = getCommand("rtp");
        if (rtpCmd != null) {
            RtpCommand executor = new RtpCommand(rtpMenu, messages);
            rtpCmd.setExecutor(executor);
            rtpCmd.setTabCompleter(executor);
        }

        PluginCommand adminCmd = getCommand("icertp");
        if (adminCmd != null) {
            IceRtpCommand executor = new IceRtpCommand(this, messages);
            adminCmd.setExecutor(executor);
            adminCmd.setTabCompleter(executor);
        }

        Bukkit.getAsyncScheduler().runAtFixedRate(
                this,
                task -> cooldowns.purgeExpired(System.currentTimeMillis()),
                5,
                5,
                TimeUnit.MINUTES
        );
    }

    @Override
    public void onDisable() {
        if (rtpMenu != null) {
            rtpMenu.closeAll();
        }
    }

    public void reloadPlugin() {
        rtpMenu.closeAll();
        settings.reload();
        messages.reload();
    }
}
