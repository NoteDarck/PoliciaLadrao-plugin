package br.com.policia.ladrao;

import br.com.policia.ladrao.arena.ArenaManager;
import br.com.policia.ladrao.command.PlCommand;
import br.com.policia.ladrao.game.MatchManager;
import br.com.policia.ladrao.listener.GameListener;
import org.bukkit.plugin.java.JavaPlugin;

public final class PoliciaLadraoPlugin extends JavaPlugin {
    private ArenaManager arenaManager;
    private MatchManager matchManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        arenaManager = new ArenaManager(this);
        arenaManager.load();
        matchManager = new MatchManager(this, arenaManager);
        getCommand("pl").setExecutor(new PlCommand(this, arenaManager, matchManager));
        getCommand("pl").setTabCompleter(new PlCommand(this, arenaManager, matchManager));
        getServer().getPluginManager().registerEvents(new GameListener(this, matchManager), this);
        getLogger().info("PoliciaLadrao ativado com " + arenaManager.all().size() + " arena(s).");
    }

    @Override
    public void onDisable() {
        if (matchManager != null) matchManager.shutdown();
    }

    public ArenaManager arenaManager() { return arenaManager; }
    public MatchManager matchManager() { return matchManager; }
}
