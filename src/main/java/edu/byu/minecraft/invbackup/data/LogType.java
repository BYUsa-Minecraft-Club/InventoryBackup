package edu.byu.minecraft.invbackup.data;

import com.mojang.serialization.Codec;

public enum LogType {
    JOIN(10),
    QUIT(10),
    DEATH(10),
    WORLD_CHANGE(10),
    FORCE(10);

    public static final Codec<LogType> CODEC = Codec.STRING.xmap(LogType::valueOf, LogType::name);
    public final int maxSaves;

    private LogType(int maxSaves) {
        this.maxSaves = maxSaves;
    }
}
