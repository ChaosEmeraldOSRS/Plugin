package cc.chaosemerald;

import net.runelite.client.config.*;

@ConfigGroup(ChaosEmeraldConfig.GROUP)
public interface ChaosEmeraldConfig extends Config {

    String GROUP = "ChaosEmerald";

    // Website Sharing
    @ConfigSection(
        name = "Website Sharing",
        description = "Toggle which data is sent to the configured website URL",
        position = 1
    )
    String websiteDataSection = "websiteSharing";

    @ConfigItem(
        keyName = "baseUrl",
        name = "Website URL",
        description = "The website the plugin sends data. Keep as default!",
        section = websiteDataSection,
        position = 1
    )

    default String baseUrl(){
        return "https://plugin.chaosemerald.cc";
    }

    @ConfigItem(
        keyName = "dataSharing",
        name = "Send Data to the Website URL",
        description = "Send any data that is checked below to the configured website URL.",
        warning = "This sends your RSN, IP address and the game data you turn on below to the configured website, which is not controlled or verified by RuneLite developers.",
        section = websiteDataSection,
        position = 2
    )
    default boolean dataSharing(){
        return false;
    }

    @ConfigItem(
        keyName = "sendLoot",
        name = "Loot",
        description = "Send loot logs to the configured url when data sharing is enabled.",
        section = websiteDataSection,
        position = 3
    )
    default boolean sendLoot(){
        return false;
    }

    @ConfigItem(
        keyName = "sendClanBroadcasts",
        name = "Clan Broadcasts",
        description = "Send any clan broadcasts seen in the chat when data sharing is enabled.",
        section = websiteDataSection,
        position = 4
    )
    default boolean sendClanBroadcasts(){
        return false;
    }

    @ConfigItem(
        keyName = "sendXP",
        name = "Levels / XP",
        description = "Send Levels and XP every minute for SOTW when data sharing is enabled.",
        section = websiteDataSection,
        position = 5
    )
    default boolean sendXP(){
        return false;
    }

    @ConfigItem(
        keyName = "sendCombatAchievements",
        name = "Combat Achievements",
        description = "Send Combat Achievements on completion when data sharing is enabled.",
        section = websiteDataSection,
        position = 6
    )
    default boolean sendCombatAchievements(){
        return false;
    }

    @ConfigItem(
        keyName = "sendAchievementDiaries",
        name = "Achievement Diaries",
        description = "Send Achievement Diaries on completion when data sharing is enabled.",
        section = websiteDataSection,
        position = 7
    )
    default boolean sendAchievementDiaries(){
        return false;
    }

    @ConfigItem(
        keyName = "sendQuests",
        name = "Quests",
        description = "Send Quests on completion when data sharing is enabled.",
        section = websiteDataSection,
        position = 8
    )
    default boolean sendQuests(){
        return false;
    }
    // End Website Sharing

    // Sidebar
    @ConfigSection(
        name = "Sidebar",
        description = "Sidebar settings",
        closedByDefault = true,
        position = 10
    )
    String sidebarSection = "sidebar";

    @ConfigItem(
        keyName = "showSidebar",
        name = "Show sidebar",
        description = "Show the ChaosEmerald panel",
        section = sidebarSection,
        position = 0
    )
    default boolean showSidebar(){
        return true;
    }

    @Range(min = 1, max = 100)
    @ConfigItem(
        keyName = "sidebarPriority",
        name = "Sidebar position",
        description = "Lower numbers sit higher in the sidebar",
        section = sidebarSection,
        position = 1
    )
    default int sidebarPriority(){
        return 5;
    }

    // End Sidebar
}
