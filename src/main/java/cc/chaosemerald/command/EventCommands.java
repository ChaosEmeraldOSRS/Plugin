package cc.chaosemerald.command;

import cc.chaosemerald.ChaosEmeraldApiClient;
import cc.chaosemerald.panel.data.EventRecord;
import cc.chaosemerald.panel.data.OTWEventRecord;
import cc.chaosemerald.panel.data.PanelRecord;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.MessageNode;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.chat.ChatColorType;
import net.runelite.client.chat.ChatCommandManager;
import net.runelite.client.chat.ChatMessageBuilder;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

@Singleton
public class EventCommands {

    private final ChatCommandManager chatCommandManager;
    private final ChaosEmeraldApiClient apiClient;
    private final ClientThread clientThread;
    private final Client client;

    @Inject
    EventCommands(ChatCommandManager chatCommandManager, ChaosEmeraldApiClient apiClient, ClientThread clientThread,  Client client){
        this.chatCommandManager = chatCommandManager;
        this.apiClient = apiClient;
        this.clientThread = clientThread;
        this.client = client;
    }

    public void registerCommands(){
        chatCommandManager.registerCommand("!Botw", (message, text) -> respondToCommand(message, record -> getOTW("Boss of the Week", record.getBossOfTheWeek())));
        chatCommandManager.registerCommand("!Sotw", (message, text) -> respondToCommand(message, record -> getOTW("Skill of the Week", record.getSkillOfTheWeek())));
        chatCommandManager.registerCommand("!Event", (message, text) -> respondToCommand(message, this::getNextEvent));
    }

    public void unregisterCommands(){
        chatCommandManager.unregisterCommand("!Botw");
        chatCommandManager.unregisterCommand("!Sotw");
        chatCommandManager.unregisterCommand("!Event");
    }

    private void respondToCommand(ChatMessage message, Function<PanelRecord, String> reply){
        apiClient.fetchPanel(record -> clientThread.invoke(() -> {
            MessageNode node = message.getMessageNode();
            node.setRuneLiteFormatMessage(reply.apply(record));
            client.refreshChat();
        }), () -> {});
    }

    private String getOTW(String label, OTWEventRecord otw){
        ChatMessageBuilder b = new ChatMessageBuilder();
        b.append(ChatColorType.NORMAL);
        b.append(label + ": ");

        if(otw == null)
            return b.append(ChatColorType.HIGHLIGHT)
                    .append(label + " is currently rolling, run the command again in a few minutes.")
                    .build();

        Instant starts = Instant.parse(otw.getStartsAt());
        Instant ends = Instant.parse(otw.getEndsAt());

        b.append(ChatColorType.HIGHLIGHT);
        b.append(otw.getSubject());
        b.append(ChatColorType.NORMAL);

        if(Instant.now().isBefore(starts))
            return b.append(" - Starts " + getEventStartInTimezone(starts))
                    .build();

        return b.append(" - Ends " + getEventStartInTimezone(ends)).build();
    }

    private String getNextEvent(PanelRecord record){
        ChatMessageBuilder b = new ChatMessageBuilder();
        b.append(ChatColorType.NORMAL);
        b.append("Next clan event: ");

        Instant now = Instant.now();

        for(EventRecord e : record.getEvents()){
            Instant starts = Instant.parse(e.getStartsAt());
            Instant ends = Instant.parse(e.getEndsAt());
            if(!ends.isAfter(now))
                continue;

            b.append(ChatColorType.HIGHLIGHT);
            b.append(e.getTitle());
            b.append(ChatColorType.NORMAL);

            if(e.getLocation() != null)
                b.append(" at " + e.getLocation());
            if(e.getWorld() != null)
                b.append(" (W" + e.getWorld() + ")");

            return b.append(starts.isAfter(now) ? " - Starts " + getEventStartInTimezone(starts) : " - Live now, ends " + getEventStartInTimezone(ends))
                    .build();
        }

        return b.append("None planned right now, keep an eye on Discord!")
                .build();
    }

    private String getEventStartInTimezone(Instant time){
        Duration left = Duration.between(Instant.now(), time);
        long days = left.toDays();
        long hours = left.toHours() % 24;
        long minutes = Math.max(1, left.toMinutes() % 60);

        String in = days > 0 ? days + "d " + hours  + "h" : hours > 0 ? hours + "h " + minutes + "m" : minutes + "m";

        return " in " + in;
    }
}
