package pluginsfix.icertp.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public final class RtpMenuHolder implements InventoryHolder {
    private final UUID viewerId;
    private Inventory inventory;

    public RtpMenuHolder(UUID viewerId) {
        this.viewerId = viewerId;
    }

    public UUID viewerId() {
        return viewerId;
    }

    public void bind(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
