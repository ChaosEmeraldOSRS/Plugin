package cc.chaosemerald.trackers.combattask;

import cc.chaosemerald.ChaosEmeraldApiClient;
import cc.chaosemerald.trackers.Tracker;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Singleton
public class CombatTaskTracker implements Tracker {

    private static final Pattern COMBAT_TASK = Pattern.compile("^Congratulations, you've completed an? (?<tier>\\w+) combat task: (?<task>.+?)(?: \\(\\d+ points?\\))?\\.?$");

    private static final String[] TIERS = {
            "Easy", "Medium",
            "Hard", "Elite",
            "Master", "Grandmaster"
    };

    private static final int[] THRESHOLDS = {
            VarbitID.CA_THRESHOLD_EASY, VarbitID.CA_THRESHOLD_MEDIUM,
            VarbitID.CA_THRESHOLD_HARD, VarbitID.CA_THRESHOLD_ELITE,
            VarbitID.CA_THRESHOLD_MASTER, VarbitID.CA_THRESHOLD_GRANDMASTER
    };

    private final ChaosEmeraldApiClient apiClient;
    private final Client client;

    @Inject
    CombatTaskTracker(ChaosEmeraldApiClient apiClient, Client client){
        this.apiClient = apiClient;
        this.client = client;
    }

    @Subscribe
    public void onChatMessage(ChatMessage e){
        if(e.getType() != ChatMessageType.GAMEMESSAGE)
            return;

        String message = Text.removeTags(e.getMessage());
        if(!message.contains("combat task"))
            return;

        Matcher m = COMBAT_TASK.matcher(message);
        if(!m.find())
            return;

        String tier = m.group("tier");
        String task = m.group("task");

        int points = 0;
        for(int i = 0; i < TIERS.length; i++){
            if(TIERS[i].equalsIgnoreCase(tier))
                points = (i + 1);
        }

        int totalPoints = client.getVarbitValue(VarbitID.CA_POINTS);
        int before = totalPoints - points;

        String tierCompleted = null;
        for(int i = 0; i < TIERS.length; i++){
            int threshold = client.getVarbitValue(THRESHOLDS[i]);
            if(before < threshold && totalPoints >= threshold)
                tierCompleted = TIERS[i];
        }

        CombatTaskRecord record = new CombatTaskRecord(
            tier,
            task,
            totalPoints,
            tierCompleted
        );

        apiClient.sendCombatTaskPayload(record);
    }
}
