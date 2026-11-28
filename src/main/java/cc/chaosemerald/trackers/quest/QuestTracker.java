package cc.chaosemerald.trackers.quest;

import cc.chaosemerald.ChaosEmeraldApiClient;
import cc.chaosemerald.trackers.Tracker;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.eventbus.Subscribe;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.EnumSet;
import java.util.Set;

@Singleton
public class QuestTracker implements Tracker {

    private final Set<Quest> finished = EnumSet.noneOf(Quest.class);
    private boolean isReady;
    private int ticksTillCheck;

    private final ChaosEmeraldApiClient apiClient;
    private final Client client;

    @Inject
    QuestTracker(ChaosEmeraldApiClient apiClient, Client client){
        this.apiClient = apiClient;
        this.client = client;
    }

    @Subscribe
    public void onGameTick(GameTick e){
        if(!isReady){
            if(client.getLocalPlayer() != null && client.getLocalPlayer().getName() != null){
                for(Quest q : Quest.values()){
                    if(q.getState(client) == QuestState.FINISHED)
                        finished.add(q);
                }
                isReady = true;
                return;
            }
        }

        if(ticksTillCheck > 0){
            ticksTillCheck--;
            findNewlyCompletedQuests();
        }
    }

    @Subscribe
    public void onVarbitChanged(VarbitChanged e){
        if(isReady && e.getVarbitId() == VarbitID.QUESTS_COMPLETED_COUNT)
            ticksTillCheck = 3;
    }

    private void findNewlyCompletedQuests(){
        for(Quest q : Quest.values()){
            if(finished.contains(q) || q.getState(client) != QuestState.FINISHED)
                continue;

            finished.add(q);
            ticksTillCheck = 0;

            QuestRecord questRecord = new QuestRecord(
                    q.getName(),
                    client.getVarpValue(VarPlayerID.QP),
                    client.getVarbitValue(VarbitID.QP_MAX),
                    client.getVarbitValue(VarbitID.QUESTS_COMPLETED_COUNT),
                    client.getVarbitValue(VarbitID.QUESTS_TOTAL_COUNT)
            );

            apiClient.sendQuestPayload(questRecord);
        }
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged e){
        if(e.getGameState() == GameState.LOGIN_SCREEN || e.getGameState() == GameState.HOPPING)
            reset();
    }

    private void reset(){
        finished.clear();
        isReady = false;
        ticksTillCheck = 0;
    }

}
