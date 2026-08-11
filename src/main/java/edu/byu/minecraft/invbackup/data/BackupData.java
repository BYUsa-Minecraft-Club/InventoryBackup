package edu.byu.minecraft.invbackup.data;

import com.mojang.serialization.Codec;
import edu.byu.minecraft.InventoryBackup;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.*;

public class BackupData extends SavedData {
    private final Map<LogType, List<PlayerBackupData>> data;

    public static final Codec<BackupData> CODEC = Codec.unboundedMap(
            LogType.CODEC,
            Codec.list(PlayerBackupData.CODEC)
    ).xmap(
            BackupData::new,
            BackupData::getData
    );

    public BackupData(Map<LogType, List<PlayerBackupData>> data) {
        this.data = new EnumMap<>(LogType.class);
        for(var entry : data.entrySet()) {
            this.data.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }
    }

    public BackupData() {
        this(new HashMap<>());
    }

    public Map<LogType, List<PlayerBackupData>> getData() {
        return this.data;
    }

    public void addBackup(PlayerBackupData backup) {
        if (!data.containsKey(backup.logType())) {
            data.put(backup.logType(), new LinkedList<>());
        }
        data.get(backup.logType()).add(backup);

        while (backup.logType().maxSaves < data.get(backup.logType()).size()) {
            data.get(backup.logType()).removeFirst();
        }

        setDirty();
    }

    public static BackupData getServerState(MinecraftServer server, UUID player) {
        return server.getDataStorage()
                .computeIfAbsent(new SavedDataType<>(
                        Identifier.fromNamespaceAndPath(InventoryBackup.MOD_ID, player.toString()),
                        BackupData::new,
                        CODEC,
                        null)
                );
    }
}
