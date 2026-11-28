package br.com.policia.ladrao.game;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.arena.Arena;
import br.com.policia.ladrao.arena.ArenaManager;
import org.bukkit.entity.Player;
import java.util.*;

public final class MatchManager {
    private final PoliciaLadraoPlugin plugin; private final ArenaManager arenas; private final Map<String, Match> matches = new HashMap<>(); private final Map<UUID, Match> byPlayer = new HashMap<>();
    public MatchManager(PoliciaLadraoPlugin plugin, ArenaManager arenas) { this.plugin = plugin; this.arenas = arenas; }
    public Match match(Arena a) { return matches.computeIfAbsent(a.name().toLowerCase(Locale.ROOT), k -> new Match(plugin, a)); }
    public Match match(Player p) { return byPlayer.get(p.getUniqueId()); }
    public boolean join(Player p, Arena a) { if (match(p) != null) return false; Match m = match(a); if (!m.join(p)) return false; byPlayer.put(p.getUniqueId(), m); return true; }
    public void leave(Player p) { Match m = byPlayer.remove(p.getUniqueId()); if (m != null) m.leave(p); }
    public Collection<Match> all() { return Collections.unmodifiableCollection(matches.values()); }
    public void shutdown() { matches.values().forEach(Match::shutdown); byPlayer.clear(); }
}
