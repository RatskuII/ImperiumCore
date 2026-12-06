package dev.RatFjc.ImperiumCore;

import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

public final class Keys extends Utility {

    // Key to allow night vision
    public static final NamespacedKey NV = new NamespacedKey(plugin, "NV");

    // Keys related to AFK
    public static final NamespacedKey AFK = new NamespacedKey(plugin, "AFK");
    public static final NamespacedKey POST = new NamespacedKey(plugin, "post-afk");
    public static final NamespacedKey PRE = new NamespacedKey(plugin, "pre-afk");
    public static final NamespacedKey KICKTIME = new NamespacedKey(plugin, "kick-afk");

    public static final NamespacedKey STUN = new NamespacedKey(plugin, "stun_afk-effect");

    // Keys related to BetterGod
    public static final NamespacedKey GOD = new NamespacedKey(plugin, "god");
    public static final NamespacedKey GOD_CONTEXT = new NamespacedKey(plugin, "god-context");

    // Keys related to punishment entries
    public static final NamespacedKey MUTE = new NamespacedKey(plugin, "muted");
    public static final NamespacedKey MUTE_DURATION = new NamespacedKey(plugin, "mute-duration");

    // Keys related to PetConverter
    public static final NamespacedKey PET_UI = new NamespacedKey(plugin, "pet-ui");

    // Keys related to invisible item frames
    public static final NamespacedKey INVIS_FRAME = new NamespacedKey(plugin, "invis-frame");
    public static final NamespacedKey GLOW_FRAME = new NamespacedKey(plugin, "invis-glow");

    // Keys related to quests
    public static final NamespacedKey QUEST = new NamespacedKey(plugin, "quest-item");
    public static final NamespacedKey PROGRESSION = new NamespacedKey(plugin, "quest-progression");

    // Keys related to FriendsAPI
    public static final NamespacedKey FRIENDS = new NamespacedKey(plugin, "friends");
    public static final NamespacedKey FRIEND_LOCK = new NamespacedKey(plugin, "friends-lock");

    // Keys related to StackResize
    public static final NamespacedKey DUMMY = new NamespacedKey(plugin, "stackresize-dummy");

    // Keys related to BossLevelSystem
    public static final NamespacedKey BOSS_XP = new NamespacedKey(plugin, "boss-xp");
    public static final NamespacedKey BOSS_LVL = new NamespacedKey(plugin, "boss-lvl");

    // Keys related to LocalDiff
    public static final NamespacedKey LOCAL_DIFF = new NamespacedKey(plugin, "local-diff");

    // Keys related to ClaimFly
    public static final NamespacedKey FLYSTATE = new NamespacedKey(plugin, "fly-state");

    // Keys related to Upgrades
    public static final NamespacedKey UPGRADE = new NamespacedKey(plugin, "upgrade");

    // Key to toggle experimental features
    public static final NamespacedKey ALLOW_EXPERIMENTAL = new NamespacedKey(plugin, "allow_experimental");
}
