# ChaosEmerald Plugin

A helper for the ChaosEmerald clan. Use the sidebar to view clan events and send real-time data for all ChaosEmerald event and Discord achievement logging purposes.
It is not recommended to use this plugin if you're not in the ChaosEmerald clan as its features are specific to our website.

[![Total installs](https://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/installs/plugin/chaosemerald)](https://runelite.net/plugin-hub/show/chaosemerald)
[![Plugin rank](https://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/rank/plugin/chaosemerald)](https://runelite.net/plugin-hub/show/chaosemerald)

## Features

The plugin features a sidebar that allows you to:
- See your profile avatar, Clan Favour and current Clan Rank
- Send your currently worn outfit to the website and add it to your Clan Profile
- See Boss of the Week, Skill of the Week placements and other upcoming Clan events
- See the latest high value drops

The plugin also sends data about your player to the website to log the following options:

- Loot: Sends the source, kill count, items dropped, gear worn and inventory at the point of the drop. Tracks NPC Loot, Pets, Collection Logs, Clue Scrolls, Pickpockets, Barrows and Lunar Chest KC including Bosses killed before chest open and raid completions.
<br /><br />
- Clan Broadcasts: Sends **all** clan broadcasts to the website. This does NOT send player messages. Used to track coffer donations, get achievements by players who don't have the plugin or are on mobile and provides a source of finding names from drops.
<br /><br />
- Levels / XP: Sends a snapshot of your levels on login, and once per minute sends any new XP gains. Used for real-time Skill of the Week tracking and Discord achievements.
<br /><br />
- Combat Achievements: Sends completed combat achievements. Used for Discord achievements.
<br /><br />
- Achievement Diaries: Sends completed achievement diary tiers. Used for Discord achievements.
<br /><br />
- Quests: Sends completed quests. Used for Discord achievements.

### Collection Log Profile Sync
By right clicking the Collection Log interface's ☰ button, you can sync your entire player history of collection logs, achievements, pets, etc. to be displayed on your Clan Profile.

## Chat Commands
Type these in any chat and they will be replaced for anyone with the plugin installed.
- `!botw`: the current Boss of the Week and when it ends, in your local time.
- `!sotw`: the current Skill of the Week and when it ends, in your local time.
- `!event`: the next clan event, where and when it starts, in your local time.

## Privacy
As the plugin sends data to an external website, all data sharing is disabled by default.<br />
The ChaosEmerald website is set up to ignore any requests that come from players not in our Clan Channel.
<br /><br />
By turning on settings you agree for the data to be sent to the website. When Data Sharing is enabled, the plugin sends a heartbeat every 10 minutes you're online to check that the plugin is active.
<br />

Every feature that sends data is **off by default**, however every request that sends data includes your RSN, clan chat name, world and your current character appearance.

The sidebar asks the website for your profile and clan info using your RSN, even with data sharing off. Turn off Show sidebar to stop this.

Chat commands (`!botw`, `!sotw`, `!event`) ask the website for the same information as the sidebar, using your RSN, each time one is used in a chat you can see, including when another player types it.
## Configuration

| Setting | Default | What it does                                                                            |
|---|---|-----------------------------------------------------------------------------------------|
| Website URL | ChaosEmerald website | Where all data is sent. Leave as default.                                               |
| Data Sharing | Off | Enable data sharing to the configured website. Turns every setting below when disabled. |
| Loot | Off | Send loot logs to the configured url.                                                   |
| Clan Broadcasts | Off | Send any clan broadcasts seen in the chat when data sharing is enabled.                 |
| Levels / XP | Off | Send Levels and XP every minute for SOTW                                                |
| Combat Achievements | Off | Send Combat Achievements on completion                                                  |
| Achievement Diaries | Off | Send Achievement Diaries on completion                                                  |
| Quests | Off | Send quests on completion.                                                              |
| Show sidebar | On | Shows the ChaosEmerald sidebar panel                                                    |
| Sidebar position | 5 | Lower numbers sit higher in the sidebar                                                 |

You can copy the recommended settings from the website guide, then type `::ceimport` into the chat to apply them.

## License

BSD 2-Clause. See [LICENSE](LICENSE).
