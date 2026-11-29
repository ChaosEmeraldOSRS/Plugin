package cc.chaosemerald.heartbeat;

import cc.chaosemerald.ChaosEmeraldConfig;
import cc.chaosemerald.ChaosEmeraldApiClient;
import cc.chaosemerald.trackers.Tracker;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.eventbus.Subscribe;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class HeartbeatTracker implements Tracker {

    private static final int CHECK_IN_TICKS = 1000;

    private final Client client;
    private final ChaosEmeraldConfig config;
    private final ChaosEmeraldApiClient apiClient;

    private int lastCheckInTick = -1;

    @Inject
    HeartbeatTracker(Client client, ChaosEmeraldConfig config, ChaosEmeraldApiClient apiClient){
        this.client = client;
        this.config = config;
        this.apiClient = apiClient;
    }

    @Subscribe
    public void onGameTick(GameTick e){
        if(client.getGameState() != GameState.LOGGED_IN || client.getLocalPlayer() == null)
            return;

        int now = client.getTickCount();
        if(lastCheckInTick != -1 && now - lastCheckInTick < CHECK_IN_TICKS)
            return;

        lastCheckInTick = now;
        apiClient.sendHeartbeatPayload(build(true));
    }

    private HeartbeatRecord build(boolean sharing){
        return new HeartbeatRecord(new HeartbeatRecord.Settings(
            sharing && config.sendLoot(),
            sharing && config.sendXP(),
            sharing && config.sendQuests(),
            sharing && config.sendCombatAchievements(),
            sharing && config.sendAchievementDiaries(),
            sharing && config.sendClanBroadcasts()
        ));
    }

    public void sendNow(){
        lastCheckInTick = -1;
    }

    @Override
    public void onDisable(){
        if(client.getGameState() == GameState.LOGGED_IN)
            apiClient.sendHeartbeatPayload(build(false));
        lastCheckInTick = -1;
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged e){
        if(e.getGameState() == GameState.LOGIN_SCREEN)
            lastCheckInTick = -1;
    }
}