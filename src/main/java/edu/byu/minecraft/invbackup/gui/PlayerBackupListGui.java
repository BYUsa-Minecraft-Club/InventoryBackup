package edu.byu.minecraft.invbackup.gui;

import edu.byu.minecraft.InventoryBackup;
import edu.byu.minecraft.invbackup.data.LogType;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;

public class PlayerBackupListGui extends PagedGui {
    private final UUID targetUUID;
    private final String playerName;
    private int ticker = 0;
    private List<LogType> types;

    public PlayerBackupListGui(UUID uuid, String playerName, ServerPlayer player) {
        super(player);
        this.targetUUID = uuid;
        this.playerName = playerName;
        this.setTitle(Component.nullToEmpty(playerName + "'s Backups"));
        this.types = getLogTypes();
        this.updateDisplay();
    }

    @Override
    protected int getPageAmount() {
        return 1;
    }

    @Override
    protected GuiSlot getElement(int id) {
        if (id < this.types.size()) {
            LogType logType = types.get(id);

            var element = GuiSlot.builder(GuiConfig.logTypeItem(logType), GuiUtils.readableLogType(logType) + " Backups")
                    .setCallback(() -> new TypedBackupListGui(targetUUID, playerName, logType, player).open());

            return GuiSlot.of(element);
        }
        else if (id == 9) {
            return GuiSlot.of(GuiSlot.builder(GuiUtils.getPlayerHead(targetUUID, playerName), "Live Inventory")
                    .setCallback(() -> new LiveInventoryGui(playerName, this, player).open()));
        }
        else if (id == 10) {
            var element = GuiSlot.builder(Items.CHEST, "All Backups")
                    .setCallback(() -> new TypedBackupListGui(targetUUID, playerName, null, player).open());

            return GuiSlot.of(element);
        }

        return GuiSlot.empty();
    }

    @Override
    protected GuiSlot getNavElement(int id) {
        if(id == 0) {
            return GuiSlot.back(() -> new AllBackupListGui(player).open());
        }
        return GuiSlot.empty();
    }

    @Override
    public void onTick() {
        this.ticker++;
        if (this.ticker % 100 == 0) {
            this.types = getLogTypes();
            this.updateDisplay();
        }
        super.onTick();
    }

    private List<LogType> getLogTypes() {
        return new ArrayList<>(InventoryBackup.data.getBackupData(player.level().getServer(), targetUUID).getData().keySet());
    }
}
