package cc.chaosemerald.command;

import cc.chaosemerald.ChaosEmeraldConfig;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.CommandExecuted;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.util.Map;
import java.util.Set;

@Singleton
public class ConfigImport {

    private static final Set<String> IMPORTABLE_CONFIG = Set.of(
        "dataSharing", "sendLoot", "sendXP",
        "sendQuests", "sendAchievementDiaries",
        "sendCombatAchievements", "sendClanBroadcasts"
    );

    private final Client client;
    private final ConfigManager configManager;
    private final Gson gson;

    @Inject
    ConfigImport(Client client, ConfigManager configManager, Gson gson){
        this.client = client;
        this.configManager = configManager;
        this.gson = gson;
    }

    @Subscribe
    public void onCommandExecuted(CommandExecuted e){
        if(!e.getCommand().equalsIgnoreCase("ceimport"))
            return;

        JsonObject root = readClipboard();
        JsonElement version = root != null ? root.get("chaosemerald") : null;

        if(version == null || !version.isJsonPrimitive() ||
                !version.getAsJsonPrimitive().isNumber() ||
                version.getAsInt() != 1 ||
                !root.has("settings") ||
                !root.get("settings").isJsonObject()){
            client.addChatMessage(ChatMessageType.CONSOLE, "", "[ChaosEmerald] Your clipboard doesn't have any ChaosEmerald settings. Copy them from the website!", null);
            return;
        }

        int configApplied = 0;
        for(Map.Entry<String, JsonElement> entry : root.getAsJsonObject("settings").entrySet()){
            JsonElement value = entry.getValue();

            if(!IMPORTABLE_CONFIG.contains(entry.getKey()) || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean())
                continue;

            configManager.setConfiguration(ChaosEmeraldConfig.GROUP, entry.getKey(), value.getAsBoolean());
            configApplied++;
        }

        client.addChatMessage(ChatMessageType.CONSOLE, "", "[ChaosEmerald] " + configApplied + " settings imported.", null);
    }

    private JsonObject readClipboard(){
        try{
            String text = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            return gson.fromJson(text, JsonObject.class);
        } catch (Exception e) {
            return null;
        }
    }
}
