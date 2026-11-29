package cc.chaosemerald;

import cc.chaosemerald.command.ConfigImport;
import cc.chaosemerald.command.EventCommands;
import cc.chaosemerald.panel.ChaosEmeraldPanel;
import cc.chaosemerald.heartbeat.HeartbeatTracker;
import cc.chaosemerald.trackers.Tracker;
import cc.chaosemerald.trackers.accountsync.AccountSyncTracker;
import cc.chaosemerald.trackers.achievementdiary.AchievementDiaryTracker;
import cc.chaosemerald.trackers.collection.CollectionLogTracker;
import cc.chaosemerald.trackers.combattask.CombatTaskTracker;
import cc.chaosemerald.trackers.loot.barrows.BarrowsTracker;
import cc.chaosemerald.trackers.loot.clues.ClueTracker;
import cc.chaosemerald.trackers.clanbroadcast.ClanBroadcastTracker;
import cc.chaosemerald.trackers.loot.LootTracker;
import cc.chaosemerald.trackers.loot.moons.MoonsTracker;
import cc.chaosemerald.trackers.pet.PetTracker;
import cc.chaosemerald.trackers.quest.QuestTracker;
import cc.chaosemerald.trackers.xp.XPTracker;
import com.google.inject.Provides;
import javax.inject.Inject;

import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import javax.swing.SwingUtilities;

import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@PluginDescriptor(
    name = "ChaosEmerald",
    description = "Helper for the ChaosEmerald clan website.",
    tags = {"clan", "loot", "coffer", "kc"}
)
public class ChaosEmeraldPlugin extends Plugin {

    @Inject
    private ChaosEmeraldConfig config;

    @Inject
    private ClientToolbar clientToolbar;
    private ChaosEmeraldPanel panel;
    private NavigationButton navButton;
    private boolean loggedIn;

    @Inject
    private EventBus eventBus;

    @Inject
    private HeartbeatTracker heartbeatTracker;

    @Inject
    private LootTracker lootTracker;

    @Inject
    private MoonsTracker moonsTracker;

    @Inject
    private BarrowsTracker barrowsTracker;

    @Inject
    private ClanBroadcastTracker broadcastTracker;

    @Inject
    private ClueTracker clueTracker;

    @Inject
    private CollectionLogTracker collectionLogTracker;

    @Inject
    private XPTracker xpTracker;

    @Inject
    private PetTracker petTracker;

    @Inject
    private CombatTaskTracker combatTaskTracker;

    @Inject
    private QuestTracker questTracker;

    @Inject
    private AchievementDiaryTracker achievementDiaryTracker;

    @Inject
    private AccountSyncTracker accountSyncTracker;

    @Inject
    private ConfigImport configImport;

    @Inject
    private EventCommands eventCommands;

    @Inject
    private Client client;

    private boolean reloadPanel;
    private final Set<Tracker> trackerRegistry = new HashSet<>();

    @Override
    protected void startUp() throws Exception {
        eventBus.register(configImport);

        syncTrackers();
        loadPanel();
        eventCommands.registerCommands();
    }

    @Override
    protected void shutDown() throws Exception {
        unregisterTracker(accountSyncTracker);
        unregisterLoot();
        unregisterTracker(broadcastTracker);
        unregisterTracker(xpTracker);
        unregisterTracker(combatTaskTracker);
        unregisterTracker(achievementDiaryTracker);
        unregisterTracker(questTracker);
        unregisterTracker(heartbeatTracker);
        eventBus.unregister(configImport);

        eventCommands.unregisterCommands();
        unloadPanel();
    }

    public void unregisterLoot() {
        unregisterTracker(lootTracker);
        unregisterTracker(moonsTracker);
        unregisterTracker(barrowsTracker);
        unregisterTracker(clueTracker);
        unregisterTracker(collectionLogTracker);
        unregisterTracker(petTracker);
    }

    @Provides
    ChaosEmeraldConfig provideConfig(ConfigManager configManager){
        return configManager.getConfig(ChaosEmeraldConfig.class);
    }

    @Subscribe
    public void onConfigChanged(ConfigChanged e){
        if(!e.getGroup().equals(ChaosEmeraldConfig.GROUP))
            return;

        switch(e.getKey()){
            case "showSidebar":
            case "sidebarPriority":
                unloadPanel();
                loadPanel();
                break;
            default:
                syncTrackers();
                heartbeatTracker.sendNow();
                break;
        }
    }

    private void registerTracker(Tracker tracker){
        if(trackerRegistry.contains(tracker))
            return;

        eventBus.register(tracker);
        trackerRegistry.add(tracker);
        tracker.onEnable();
    }

    private void unregisterTracker(Tracker tracker){
        if(!trackerRegistry.contains(tracker))
            return;

        eventBus.unregister(tracker);
        trackerRegistry.remove(tracker);
        tracker.onDisable();
    }

    private void setTracker(Tracker tracker, boolean state){
        if(state){
            registerTracker(tracker);
        }else{
            unregisterTracker(tracker);
        }
    }

    private void syncTrackers(){
        boolean sharing = config.dataSharing();
        boolean loot = sharing && config.sendLoot();

        setTracker(accountSyncTracker, sharing);
        setTracker(broadcastTracker, sharing && config.sendClanBroadcasts());
        setTracker(xpTracker, sharing && config.sendXP());
        setTracker(combatTaskTracker, sharing && config.sendCombatAchievements());
        setTracker(achievementDiaryTracker, sharing && config.sendAchievementDiaries());
        setTracker(questTracker, sharing && config.sendQuests());

        setTracker(lootTracker, loot);
        setTracker(moonsTracker, loot);
        setTracker(barrowsTracker, loot);
        setTracker(clueTracker, loot);
        setTracker(collectionLogTracker, loot);
        setTracker(petTracker, loot);

        setTracker(heartbeatTracker, sharing);
    }

    private void loadPanel(){
        if(!config.showSidebar() || navButton != null)
            return;

        if(panel == null)
            panel = injector.getInstance(ChaosEmeraldPanel.class);

        BufferedImage icon = ImageUtil.loadImageResource(getClass(), "panel_icon.png");

        navButton = NavigationButton.builder()
                .tooltip("ChaosEmerald")
                .icon(icon)
                .priority(config.sidebarPriority())
                .panel(panel)
                .build();

        clientToolbar.addNavigation(navButton);
    }

    private void unloadPanel(){
        if(navButton == null)
            return;

        clientToolbar.removeNavigation(navButton);
        navButton = null;
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged e){
        GameState state = e.getGameState();
        if(state == GameState.LOGGED_IN && !loggedIn){
            loggedIn = true;
            reloadPanel = true;
        }else if(state == GameState.LOGIN_SCREEN || state == GameState.HOPPING){
            loggedIn = false;
        }
    }

    @Subscribe
    public void onGameTick(GameTick tick){
        if(!reloadPanel || client.getLocalPlayer() == null || client.getLocalPlayer().getName() == null)
            return;

        reloadPanel = false;
        if(navButton != null)
            SwingUtilities.invokeLater(panel::onActivate);
    }
}