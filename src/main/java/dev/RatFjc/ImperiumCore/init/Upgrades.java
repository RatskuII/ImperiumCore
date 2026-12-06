package dev.RatFjc.ImperiumCore.init;

import dev.RatFjc.ImperiumCore.ImperiumCore;
import dev.RatFjc.ImperiumCore.Module;
import dev.RatFjc.ImperiumCore.modules.upgrades.UpgradesGUI;
import dev.RatFjc.ImperiumCore.utility.BukkitUtil;

public class Upgrades extends Module {
    @Override
    public String name() {
        return "Upgrades";
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    protected void load(ImperiumCore instance) {
        BukkitUtil.registerCommand(new UpgradesGUI.UpgradesCommand(), "upgrades");
        BukkitUtil.registerEvent(new UpgradesGUI.UpgradesInventoryListener());
    }
}
