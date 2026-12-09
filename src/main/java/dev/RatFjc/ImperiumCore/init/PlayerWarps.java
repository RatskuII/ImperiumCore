package dev.RatFjc.ImperiumCore.init;

import dev.RatFjc.ImperiumCore.ImperiumCore;
import dev.RatFjc.ImperiumCore.Module;
import dev.RatFjc.ImperiumCore.extras.configure.mod.AsyncModule;
import dev.RatFjc.ImperiumCore.modules.playerwarp.command.PWCommand;
import dev.RatFjc.ImperiumCore.modules.playerwarp.database.types.SQLiteWarpDatabase;
import dev.RatFjc.ImperiumCore.modules.playerwarp.event.listener.WarpCreationListener;
import dev.RatFjc.ImperiumCore.utility.BukkitUtil;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

// This module will remain disabled until I'm ready to use it again. In the meantime I'll find a free plugin.
public class PlayerWarps extends Module implements AsyncModule<ScheduledExecutorService> {

    private static final ScheduledExecutorService EXECUTOR = Executors.newSingleThreadScheduledExecutor();

    public static SQLiteWarpDatabase sqLite;

    @Override
    public String name() {
        return "PlayerWarps";
    }

    @Override
    public boolean enabled() {
        return false;
    }

    @Override
    protected void load(ImperiumCore instance) {
        sqLite = new SQLiteWarpDatabase();
        sqLite.connection();
        sqLite.populate();
        BukkitUtil.registerCommand(new PWCommand(), "pw");

        BukkitUtil.registerEvent(new WarpCreationListener());
    }

    @Override
    public Module module() {
        return this;
    }

    @Override
    public ScheduledExecutorService worker() {
        return EXECUTOR;
    }

    public static ScheduledExecutorService executor() {
        return EXECUTOR;
    }

    @Override
    public CompletableFuture<Void> operation(Runnable action) {
        return AsyncModule.super.operation(action);
    }

    @Override
    public void displayWarning() {
        AsyncModule.super.displayWarning();
    }
}
