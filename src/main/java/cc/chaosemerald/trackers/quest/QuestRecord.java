package cc.chaosemerald.trackers.quest;

import lombok.Value;

@Value
public class QuestRecord {

    String questName;
    int questPoints;
    int totalQuestPoints;
    int completedQuests;
    int totalQuests;

}
