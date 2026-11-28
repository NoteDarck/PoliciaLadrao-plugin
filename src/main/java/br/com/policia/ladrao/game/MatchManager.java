package br.com.policia.ladrao.game;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.arena.Arena;
import br.com.policia.ladrao.arena.ArenaManager;
import org.bukkit.World;
import org.bukkit.entity.Player;
import java.util.*;
import static br.com.policia.ladrao.game.GameModels.GameState;

public final class MatchManager {
    private final PoliciaLadraoPlugin plugin; private final Map<String,Match> matches=new HashMap<>(); private final Map<UUID,Match> memberships=new HashMap<>();
    public MatchManager(PoliciaLadraoPlugin plugin,ArenaManager arenas){this.plugin=plugin;}
    public Match match(Arena a){return matches.computeIfAbsent(a.name().toLowerCase(Locale.ROOT),k->new Match(plugin,a));}
    public Match match(Player p){Match m=memberships.get(p.getUniqueId());if(m!=null&&!m.contains(p.getUniqueId())&&!m.containsSpectator(p.getUniqueId())){memberships.remove(p.getUniqueId());return null;}return m;}
    public Match matchForWorld(World world){if(world==null)return null;return matches.values().stream().filter(m->world.getName().equalsIgnoreCase(m.arena().world())&&m.state()!=GameState.WAITING).findFirst().orElse(null);}
    public boolean join(Player p,Arena a){if(match(p)!=null)return false;Match m=match(a);if(!m.join(p))return false;memberships.put(p.getUniqueId(),m);return true;}
    public boolean joinSpectator(Player p,Arena a){if(match(p)!=null)return false;Match m=match(a);if(!m.joinSpectator(p))return false;memberships.put(p.getUniqueId(),m);return true;}
    public void leave(Player p){Match m=memberships.remove(p.getUniqueId());if(m!=null)m.leave(p);}
    public Collection<Match> all(){return Collections.unmodifiableCollection(matches.values());}
    public void shutdown(){matches.values().forEach(Match::shutdown);memberships.clear();}
}
