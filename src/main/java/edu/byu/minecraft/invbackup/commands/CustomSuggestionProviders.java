package edu.byu.minecraft.invbackup.commands;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import edu.byu.minecraft.InventoryBackup;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionProviders;

public class CustomSuggestionProviders {
    public static final SuggestionProvider<CommandSourceStack> ALL_PLAYERS = SuggestionProviders.serverOnly((server, context, builder) -> {
        String remaining = builder.getRemainingLowerCase();
        List<String> onlinePlayers = List.of(server.getPlayerNames());
        Map<Boolean, List<String>> hi = InventoryBackup.data.getPlayers().values().stream()
                .filter(s -> s.toLowerCase(Locale.ROOT).startsWith(remaining))
                .collect(Collectors.partitioningBy(onlinePlayers::contains));
        List<String> suggestions = hi.get(!hi.get(true).isEmpty());
        suggestions.forEach(builder::suggest);
        return builder.buildFuture();
    });
}
