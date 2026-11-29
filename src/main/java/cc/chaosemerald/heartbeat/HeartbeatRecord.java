package cc.chaosemerald.heartbeat;

import lombok.Value;

@Value
public class HeartbeatRecord {

    Settings settings;

    @Value
    public static class Settings {
        boolean sendLoot;
        boolean sendXP;
        boolean sendQuests;
        boolean sendCombatAchievements;
        boolean sendAchievementDiaries;
        boolean sendClanBroadcasts;
    }

}
