package cc.chaosemerald.trackers.accountsync;

import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class AccountSyncRecord {

    int accountType;
    Map<String, Integer> skills;
    List<Quest> quests;
    int[] combatTasks;
    List<Diary> diaries;
    List<CollectionItem> collectionLog;

    @Value
    public static class CollectionItem {
        int itemId;
        int quantity;
    }

    @Value
    public static class Quest {
        int id;
        String name;
        String state;
    }

    @Value
    public static class Diary {
        String area;
        String tier;
        boolean complete;
    }
}
