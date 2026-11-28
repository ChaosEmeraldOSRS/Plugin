package cc.chaosemerald.trackers.accountsync;

import cc.chaosemerald.ChaosEmeraldApiClient;
import cc.chaosemerald.trackers.Tracker;
import net.runelite.api.*;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.ScriptPreFired;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.eventbus.Subscribe;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Singleton
public class AccountSyncTracker implements Tracker {

    private final String[] DIARY_TIERS = {"Easy", "Medium", "Hard", "Elite"};
    private final Object[][] DIARIES = {
        {"Ardougne", VarbitID.ARDOUGNE_DIARY_EASY_COMPLETE, VarbitID.ARDOUGNE_DIARY_MEDIUM_COMPLETE, VarbitID.ARDOUGNE_DIARY_HARD_COMPLETE, VarbitID.ARDOUGNE_DIARY_ELITE_COMPLETE},
        {"Desert", VarbitID.DESERT_DIARY_EASY_COMPLETE, VarbitID.DESERT_DIARY_MEDIUM_COMPLETE, VarbitID.DESERT_DIARY_HARD_COMPLETE, VarbitID.DESERT_DIARY_ELITE_COMPLETE},
        {"Falador", VarbitID.FALADOR_DIARY_EASY_COMPLETE, VarbitID.FALADOR_DIARY_MEDIUM_COMPLETE, VarbitID.FALADOR_DIARY_HARD_COMPLETE, VarbitID.FALADOR_DIARY_ELITE_COMPLETE},
        {"Fremennik", VarbitID.FREMENNIK_DIARY_EASY_COMPLETE, VarbitID.FREMENNIK_DIARY_MEDIUM_COMPLETE, VarbitID.FREMENNIK_DIARY_HARD_COMPLETE, VarbitID.FREMENNIK_DIARY_ELITE_COMPLETE},
        {"Kandarin", VarbitID.KANDARIN_DIARY_EASY_COMPLETE, VarbitID.KANDARIN_DIARY_MEDIUM_COMPLETE, VarbitID.KANDARIN_DIARY_HARD_COMPLETE, VarbitID.KANDARIN_DIARY_ELITE_COMPLETE},
        {"Karamja", VarbitID.ATJUN_EASY_DONE, VarbitID.ATJUN_MED_DONE, VarbitID.ATJUN_HARD_DONE, VarbitID.KARAMJA_DIARY_ELITE_COMPLETE},
        {"Kourend", VarbitID.KOUREND_DIARY_EASY_COMPLETE, VarbitID.KOUREND_DIARY_MEDIUM_COMPLETE, VarbitID.KOUREND_DIARY_HARD_COMPLETE, VarbitID.KOUREND_DIARY_ELITE_COMPLETE},
        {"Lumbridge", VarbitID.LUMBRIDGE_DIARY_EASY_COMPLETE, VarbitID.LUMBRIDGE_DIARY_MEDIUM_COMPLETE, VarbitID.LUMBRIDGE_DIARY_HARD_COMPLETE, VarbitID.LUMBRIDGE_DIARY_ELITE_COMPLETE},
        {"Morytania", VarbitID.MORYTANIA_DIARY_EASY_COMPLETE, VarbitID.MORYTANIA_DIARY_MEDIUM_COMPLETE, VarbitID.MORYTANIA_DIARY_HARD_COMPLETE, VarbitID.MORYTANIA_DIARY_ELITE_COMPLETE},
        {"Varrock", VarbitID.VARROCK_DIARY_EASY_COMPLETE, VarbitID.VARROCK_DIARY_MEDIUM_COMPLETE, VarbitID.VARROCK_DIARY_HARD_COMPLETE, VarbitID.VARROCK_DIARY_ELITE_COMPLETE},
        {"Western", VarbitID.WESTERN_DIARY_EASY_COMPLETE, VarbitID.WESTERN_DIARY_MEDIUM_COMPLETE, VarbitID.WESTERN_DIARY_HARD_COMPLETE, VarbitID.WESTERN_DIARY_ELITE_COMPLETE},
        {"Wilderness", VarbitID.WILDERNESS_DIARY_EASY_COMPLETE, VarbitID.WILDERNESS_DIARY_MEDIUM_COMPLETE, VarbitID.WILDERNESS_DIARY_HARD_COMPLETE, VarbitID.WILDERNESS_DIARY_ELITE_COMPLETE}
    };

    private static final int[] COMBAT_TASK_VARPS = {
            VarPlayerID.CA_TASK_COMPLETED_0, VarPlayerID.CA_TASK_COMPLETED_1, VarPlayerID.CA_TASK_COMPLETED_2,
            VarPlayerID.CA_TASK_COMPLETED_3, VarPlayerID.CA_TASK_COMPLETED_4, VarPlayerID.CA_TASK_COMPLETED_5,
            VarPlayerID.CA_TASK_COMPLETED_6, VarPlayerID.CA_TASK_COMPLETED_7, VarPlayerID.CA_TASK_COMPLETED_8,
            VarPlayerID.CA_TASK_COMPLETED_9, VarPlayerID.CA_TASK_COMPLETED_10, VarPlayerID.CA_TASK_COMPLETED_11,
            VarPlayerID.CA_TASK_COMPLETED_12, VarPlayerID.CA_TASK_COMPLETED_13, VarPlayerID.CA_TASK_COMPLETED_14,
            VarPlayerID.CA_TASK_COMPLETED_15, VarPlayerID.CA_TASK_COMPLETED_16, VarPlayerID.CA_TASK_COMPLETED_17,
            VarPlayerID.CA_TASK_COMPLETED_18, VarPlayerID.CA_TASK_COMPLETED_19, VarPlayerID.CA_TASK_COMPLETED_20
};

    private final ChaosEmeraldApiClient apiClient;
    private final Client client;

    private final Map<Integer, Integer> collectionLog = new HashMap<>();
    private boolean isSyncing;
    private int lastItemTick = -1;
    private int lastSyncTick = -50;

    @Inject
    AccountSyncTracker(ChaosEmeraldApiClient apiClient, Client client){
        this.apiClient = apiClient;
        this.client = client;
    }

    @Override
    public void onDisable(){
        isSyncing = false;
        collectionLog.clear();
    }

    @Subscribe
    public void onMenuEntryAdded(MenuEntryAdded e){
        if(e.getActionParam1() != InterfaceID.Collection.SEARCH_TOGGLE || !e.getOption().equals("Search"))
            return;

        client.getMenu().createMenuEntry(-1)
                .setOption("CE Sync")
                .setTarget("<col=00ff00>ChaosEmerald</col>")
                .setType(MenuAction.RUNELITE)
                .onClick(entry -> sync());
    }

    private void sync(){
        if(client.getTickCount() - lastSyncTick < 50){
            client.addChatMessage(ChatMessageType.CONSOLE, "", "[ChaosEmerald] Please wait a moment for syncing again!", null);
            return;
        }

        lastSyncTick = client.getTickCount();
        collectionLog.clear();
        lastItemTick = -1;
        isSyncing = true;
        client.menuAction(-1, InterfaceID.Collection.SEARCH_TOGGLE, MenuAction.CC_OP, 1, -1, "Search", null);
    }

    @Subscribe
    public void onScriptPreFired(ScriptPreFired e){
        if(!isSyncing || e.getScriptId() != 4100 || client.getVarbitValue(VarbitID.COLLECTION_POH_HOST_BOOK_OPEN) == 1)
            return;

        Object[] args = e.getScriptEvent().getArguments();
        collectionLog.put((int) args[1], (int) args[2]);
        lastItemTick = client.getTickCount();
    }

    @Subscribe
    public void onGameTick(GameTick e){
        if(isSyncing && lastItemTick == -1 && client.getTickCount() - lastSyncTick > 10){
            isSyncing = false;
            client.addChatMessage(ChatMessageType.CONSOLE, "", "[ChaosEmerald] Sync failed, reopen your collection log and try again.", null);
            return;
        }

        if(!isSyncing || lastItemTick == -1 || client.getTickCount() < (lastItemTick + 2))
            return;

        isSyncing = false;
        apiClient.sendAccountSyncPayload(buildSnapshot());
        client.addChatMessage(ChatMessageType.CONSOLE, "", "[ChaosEmerald] Your profile sync has been sent to the website.", null);
    }

    private AccountSyncRecord buildSnapshot(){
        Map<String, Integer> skills = new HashMap<>();
        for(Skill skill : Skill.values()){
            skills.put(skill.getName(), client.getSkillExperience(skill));
        }

        List<AccountSyncRecord.Quest> quests = new ArrayList<>();
        for(Quest q : Quest.values()){
            AccountSyncRecord.Quest record = new AccountSyncRecord.Quest(
                q.getId(),
                q.getName(),
                q.getState(client).name()
            );

            quests.add(record);
        }

        int[] combatTasks = new int[COMBAT_TASK_VARPS.length];
        for(int i = 0; i < combatTasks.length; i++){
            combatTasks[i] = client.getVarpValue(COMBAT_TASK_VARPS[i]);
        }

        List<AccountSyncRecord.Diary> diaries = new ArrayList<>();
        for(Object[] diary : DIARIES){
            for(int t = 0; t < DIARY_TIERS.length; t++){
                AccountSyncRecord.Diary record = new AccountSyncRecord.Diary(
                    (String) diary[0],
                    DIARY_TIERS[t],
                    client.getVarbitValue((int) diary[t + 1]) > 0
                );

                diaries.add(record);
            }
        }

        List<AccountSyncRecord.CollectionItem> log = new ArrayList<>();
        for(Map.Entry<Integer, Integer> item : collectionLog.entrySet())
            log.add(new AccountSyncRecord.CollectionItem(item.getKey(), item.getValue()));

        return new AccountSyncRecord(
            client.getVarbitValue(VarbitID.IRONMAN),
            skills, quests, combatTasks, diaries, log
        );
    }

}
