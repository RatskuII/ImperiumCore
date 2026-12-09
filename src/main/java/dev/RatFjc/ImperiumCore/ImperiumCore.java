package dev.RatFjc.ImperiumCore;

import dev.RatFjc.ImperiumCore.extras.cmds.CoreReload;
import dev.RatFjc.ImperiumCore.extras.cmds.ToggleExperimentals;
import dev.RatFjc.ImperiumCore.extras.configure.mod.DatabaseModule;
import dev.RatFjc.ImperiumCore.extras.configure.mod.DependentModule;
import dev.RatFjc.ImperiumCore.extras.listener.MMRestrictor;
import dev.RatFjc.ImperiumCore.extras.listener.OnByDefault;
import dev.RatFjc.ImperiumCore.extras.configure.mod.AsyncModule;
import dev.RatFjc.ImperiumCore.init.*;
import dev.RatFjc.ImperiumCore.modules.afk.conf.TimerConfiguration;
import dev.RatFjc.ImperiumCore.modules.itemquests.file.QuestEntries;
import dev.RatFjc.ImperiumCore.modules.mailbox.storage.MailConfig;
import dev.RatFjc.ImperiumCore.modules.pinatacounter.CounterSaver;
import dev.RatFjc.ImperiumCore.modules.playerwarp.file.WarpSaver;
import dev.RatFjc.ImperiumCore.modules.regions.config.RegionBuilder;
import dev.RatFjc.ImperiumCore.modules.train.configuration.TrainDataSaver;
import dev.RatFjc.ImperiumCore.modules.ultrabans.data.files.PunishmentSaver;
import dev.RatFjc.ImperiumCore.modules.wild.Rtp;
import dev.RatFjc.ImperiumCore.utility.BukkitUtil;
import dev.RatFjc.ImperiumCore.utility.LogUtil;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * The global plugin instance that all modules will initialize from.
 */
public final class ImperiumCore extends JavaPlugin {

    private static ImperiumCore instance;

    // Modules
    private PetaPit petaPit;
    private TrainAddons trainAddons;
    private JoinLeave joinLeave;
    private NightVision nightVision;
    private Afk afk;
    private OffhandSlotBlocker offhandSlotBlocker;
    private BetterGod betterGod;
    private PetConverter petConverter;
    private UltraBans ultraBans;
    private HexSigns hexSigns;
    private InvisFrame invisFrame;
    private ShulkerBoxPreview shulkerBoxPreview;
    private PlayerWarps playerWarps;
    private PinataQuestCounter pinataQuestCounter;
    private MailboxModule mailboxModule;
    private FriendsAPI friendsAPI;
    private LastDeath lastDeath;
    private ClaimFly claimFly;
    private Regions regions;
    private Upgrades upgrades;

    @Override
    public void onEnable() {
        instance = this;
        init();

        load(petaPit);
        load(trainAddons);
        load(joinLeave);
        load(nightVision);
        load(afk);
        load(offhandSlotBlocker);
        load(betterGod);
        load(petConverter);
        load(ultraBans);
        load(hexSigns);
        load(invisFrame);
        load(shulkerBoxPreview);
        load(playerWarps);
        load(pinataQuestCounter);
        load(mailboxModule);
        load(friendsAPI);
        load(lastDeath);
        load(claimFly);
        load(regions);
        load(upgrades);

        BukkitUtil.registerCommand(new CoreReload(), "core-reload");
        BukkitUtil.registerCommand(new ToggleExperimentals(), "allow-experiments");
        BukkitUtil.registerEvent(new OnByDefault());
        BukkitUtil.registerEvent(new MMRestrictor());
    }

    @Override
    public void onDisable() {
        unload(trainAddons);
        shutdown();
        instance = null;
    }

    public static ImperiumCore getInstance() {
        if (instance == null) {
            instance = new ImperiumCore();
            return instance;
        }

        return instance;
    }

    public void init() {
        petaPit = new PetaPit();
        trainAddons = new TrainAddons();
        joinLeave = new JoinLeave();
        nightVision = new NightVision();
        afk = new Afk();
        offhandSlotBlocker = new OffhandSlotBlocker();
        betterGod = new BetterGod();
        petConverter = new PetConverter();
        ultraBans = new UltraBans();
        hexSigns = new HexSigns();
        invisFrame = new InvisFrame();
        shulkerBoxPreview = new ShulkerBoxPreview();
        playerWarps = new PlayerWarps();
        pinataQuestCounter = new PinataQuestCounter();
        mailboxModule = new MailboxModule();
        friendsAPI = new FriendsAPI();
        lastDeath = new LastDeath();
        claimFly = new ClaimFly();
        regions = new Regions();
        upgrades = new Upgrades();
    }

    public void load(Module module) {
        if (!module.enabled()) return;
        module.load(instance);
        module.postStartup();

        if (module instanceof AsyncModule<?> asyncModule) {
            asyncModule.displayWarning();
        }
        if (module instanceof DependentModule dependentModule) {
            dependentModule.verify(module);
        }
        if (module instanceof DatabaseModule databaseModule) {
            if (databaseModule.start()) LogUtil.log("Successfully started the necessary database.", module);
        }
    }

    public void unload(Module module) {
        if (!module.enabled()) return;

        if (module instanceof DatabaseModule databaseModule) {
            databaseModule.stop();
        }
        module.unload(instance);
    }

    /**
     * A manual list of available {@link ConfigurationSaver} instances. Yeah this is super sketchy but if it works who cares
     * @return A list of {@link ConfigurationSaver} instances
     */
    public static List<ConfigurationSaver> savers() {
        return List.of(
                new TimerConfiguration(),
                new QuestEntries(),
                new MailConfig(),
                new CounterSaver(),
                new WarpSaver(),
                new RegionBuilder(),
                new TrainDataSaver(),
                new PunishmentSaver(),
                new Rtp()
        );
    }

    private void shutdown() {
        petaPit = null;
        trainAddons = null;
        joinLeave = null;
        nightVision = null;
        afk = null;
        offhandSlotBlocker = null;
        betterGod = null;
        petConverter = null;
        ultraBans = null;
        hexSigns = null;
        invisFrame = null;
        shulkerBoxPreview = null;
        playerWarps = null;
        pinataQuestCounter = null;
        mailboxModule = null;
        friendsAPI = null;
        lastDeath = null;
        claimFly = null;
        regions = null;
        upgrades = null;

    }
}
