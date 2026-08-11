package edu.byu.minecraft.invbackup.data;

import com.mojang.serialization.Codec;
import edu.byu.minecraft.InventoryBackup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class PlayerData extends SavedData {

    private static final Codec<PlayerData> CODEC = Codec.unboundedMap(
            UUIDUtil.AUTHLIB_CODEC,
            Codec.STRING
    ).xmap(
            PlayerData::new,
            PlayerData::getPlayers
    );

    private final Map<UUID, String> players;

    public PlayerData() {
        this(new HashMap<>());
    }

    public PlayerData(Map<UUID, String> players) {
        this.players = new HashMap<>(players);
    }

    public static PlayerData getServerState(MinecraftServer server) {
        return server.getDataStorage()
                .computeIfAbsent(new SavedDataType<>(
                        Identifier.fromNamespaceAndPath(InventoryBackup.MOD_ID, "data"),
                        PlayerData::new,
                        CODEC,
                        null)
                );
    }

    public void checkPlayer(ServerPlayer player) {
        UUID playerUUID = player.getUUID();
        String playerName = player.getGameProfile().name();
        if(!players.containsKey(playerUUID) || !players.get(playerUUID).equals(playerName)) {
            players.put(playerUUID, playerName);
            setDirty();
        }
    }

    public BackupData getBackupData(MinecraftServer server, UUID uuid) {
        return BackupData.getServerState(server, uuid);
    }

    public Map<UUID, String> getPlayers() {
        return players;
    }

}
