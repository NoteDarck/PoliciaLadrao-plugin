package br.com.policia.ladrao.listener;

import br.com.policia.ladrao.PoliciaLadraoPlugin; import br.com.policia.ladrao.game.*; import org.bukkit.entity.*; import org.bukkit.event.*; import org.bukkit.event.entity.EntityDamageEvent; import org.bukkit.event.player.*; import static br.com.policia.ladrao.game.GameModels.*;

public final class GameListener implements Listener {
    private final MatchManager matches;
    public GameListener(PoliciaLadraoPlugin plugin, MatchManager matches) { this.matches=matches; }
    @EventHandler public void quit(PlayerQuitEvent e) { matches.leave(e.getPlayer()); }
    @EventHandler public void interact(PlayerInteractEntityEvent e) { if (!(e.getRightClicked() instanceof Player thief)) return; Player police=e.getPlayer(); Match m=matches.match(police); if (m != null && m.team(police.getUniqueId())==Team.POLICE && m.team(thief.getUniqueId())==Team.THIEF && police.isSneaking()) { e.setCancelled(true); m.capture(police, thief); } }
    @EventHandler public void damage(EntityDamageEvent e) { if (!(e.getEntity() instanceof Player p)) return; Match m=matches.match(p); if (m != null && m.state()!=GameState.IN_GAME) e.setCancelled(true); if (m != null && m.playerState(p.getUniqueId())==PlayerState.CAPTURED) e.setCancelled(true); }
}
