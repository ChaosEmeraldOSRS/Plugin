package cc.chaosemerald.trackers.achievementdiary;

import cc.chaosemerald.ChaosEmeraldApiClient;
import cc.chaosemerald.trackers.Tracker;
import net.runelite.api.ChatMessageType;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.util.Text;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Singleton
public class AchievementDiaryTracker implements Tracker {

    private static final Pattern DIARY = Pattern.compile("^Congratulations! You have completed all of the (?<tier>\\w+) tasks in the (?<area>.+?) area");

    private final ChaosEmeraldApiClient apiClient;

    @Inject
    AchievementDiaryTracker(ChaosEmeraldApiClient apiClient){
        this.apiClient = apiClient;
    }

    @Subscribe
    public void onChatMessage(ChatMessage e){
        if(e.getType() != ChatMessageType.GAMEMESSAGE)
            return;

        String message = Text.removeTags(e.getMessage());
        if(!message.contains("tasks in the"))
            return;

        Matcher m = DIARY.matcher(message);
        if(!m.find())
            return;

        AchievementDiaryRecord record = new AchievementDiaryRecord(
            m.group("area"),
            m.group("tier")
        );

        apiClient.sendAchievementDiaryPayload(record);
    }

}
