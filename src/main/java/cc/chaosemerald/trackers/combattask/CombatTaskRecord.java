package cc.chaosemerald.trackers.combattask;

import lombok.Value;

@Value
public class CombatTaskRecord {

    String tier;
    String task;

    int totalPoints;
    String completedTier;

}
