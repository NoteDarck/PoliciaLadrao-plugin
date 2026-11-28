package br.com.policia.ladrao.arena;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import java.util.*;

public final class ArenaManager {
    private final PoliciaLadraoPlugin plugin;
    private final Map<String, Arena> arenas = new LinkedHashMap<>();
    public ArenaManager(PoliciaLadraoPlugin plugin) { this.plugin = plugin; }
    public void load() { arenas.clear(); ConfigurationSection s = plugin.getConfig().getConfigurationSection("arenas"); if (s != null) for (String name : s.getKeys(false)) { var a = Arena.load(name, s.getConfigurationSection(name)); if (a != null) arenas.put(name.toLowerCase(Locale.ROOT), a); } }
    public void save() { for (Arena a : arenas.values()) a.save(plugin.getConfig()); plugin.saveConfig(); }
    public Arena get(String name) { return arenas.get(name.toLowerCase(Locale.ROOT)); }
    public Collection<Arena> all() { return Collections.unmodifiableCollection(arenas.values()); }
    public Arena create(String name) { Arena a = new Arena(name, plugin.getConfig().getInt("game.min-players", 2), plugin.getConfig().getInt("game.max-players", 16)); arenas.put(name.toLowerCase(Locale.ROOT), a); save(); return a; }
    public boolean remove(String name) { if (arenas.remove(name.toLowerCase(Locale.ROOT)) == null) return false; plugin.getConfig().set("arenas." + name, null); plugin.saveConfig(); return true; }
    public Arena findFor(Player p) { return arenas.values().stream().filter(a -> a.world() != null && p.getWorld().getName().equals(a.world())).findFirst().orElse(null); }
}
