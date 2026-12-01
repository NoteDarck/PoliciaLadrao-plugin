package br.com.policia.ladrao;

import br.com.policia.ladrao.arena.ArenaManager;
import br.com.policia.ladrao.command.PlCommand;
import br.com.policia.ladrao.game.MatchManager;
import br.com.policia.ladrao.listener.GameListener;
import br.com.policia.ladrao.player.ItemManager;
import br.com.policia.ladrao.player.StatsBook;
import org.bukkit.plugin.java.JavaPlugin;
public final class PoliciaLadraoPlugin extends JavaPlugin {
    private ArenaManager arenaManager; private MatchManager matchManager; private ItemManager itemManager; private StatsBook statsBook;
    @Override public void onEnable() { saveDefaultConfig(); saveResource("items.yml",false); itemManager=new ItemManager(this); statsBook=new StatsBook(this); arenaManager=new ArenaManager(this); arenaManager.load(); matchManager=new MatchManager(this,arenaManager); var command=new PlCommand(this,arenaManager,matchManager); getCommand("pl").setExecutor(command); getCommand("pl").setTabCompleter(command); getServer().getPluginManager().registerEvents(new GameListener(this,matchManager),this); getLogger().info("PoliciaLadrao ativado com "+arenaManager.all().size()+" arena(s)."); }
    @Override public void onDisable(){if(matchManager!=null)matchManager.shutdown();}
    public ArenaManager arenaManager(){return arenaManager;} public MatchManager matchManager(){return matchManager;} public ItemManager items(){return itemManager;} public StatsBook statsBook(){return statsBook;}
}
