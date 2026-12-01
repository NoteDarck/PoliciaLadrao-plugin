package br.com.policia.ladrao.listener;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.game.Match;
import br.com.policia.ladrao.game.MatchManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import static br.com.policia.ladrao.game.GameModels.*;

public final class GameListener implements Listener {
    private final PoliciaLadraoPlugin plugin;
    private final MatchManager matches;

    public GameListener(PoliciaLadraoPlugin plugin, MatchManager matches) {
        this.plugin = plugin;
        this.matches = matches;
    }

    @EventHandler
    public void quit(PlayerQuitEvent e) {
        matches.leave(e.getPlayer());
    }

    @EventHandler
    public void interact(PlayerInteractEntityEvent e) {
        if (!(e.getRightClicked() instanceof Player target)) return;
        Player source = e.getPlayer();
        Match m = matches.match(source);
        if (m == null || !m.contains(target.getUniqueId())) return;

        if (m.team(source.getUniqueId()) == Team.POLICE
                && m.team(target.getUniqueId()) == Team.THIEF && source.isSneaking()) {
            e.setCancelled(true);
            m.capture(source, target);
        } else if (m.team(source.getUniqueId()) == Team.THIEF
                && m.playerState(target.getUniqueId()) == PlayerState.CAPTURED && source.isSneaking()) {
            e.setCancelled(true);
            m.rescue(source, target);
        }
    }

    @EventHandler
    public void interactBlock(PlayerInteractEvent e) {
        Match m = matches.match(e.getPlayer());
        if (e.getAction().isRightClick() && plugin.statsBook().isStatsBook(e.getItem())) {
            e.setCancelled(true);
            if (m == null) {
                e.getItem().setAmount(0);
                e.getPlayer().sendMessage(color(plugin.getConfig().getString("messages.prefix", "")
                        + "&cEste livro só existe dentro de uma arena."));
            } else {
                plugin.statsBook().open(e.getPlayer(), m);
            }
            return;
        }
        if (e.getClickedBlock() == null || m == null) return;
        if (e.getAction().isRightClick()) {
            m.activateObjective(e.getPlayer(), e.getClickedBlock().getLocation());
            // Também verifica a fuga ao interagir; a verificação principal acontece no movimento.
            m.tryEscape(e.getPlayer());
        }
    }

    @EventHandler
    public void damage(EntityDamageEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        Match m = matches.match(p);
        if (m != null && m.state() != GameState.IN_GAME) e.setCancelled(true);
        if (m != null && (m.playerState(p.getUniqueId()) == PlayerState.CAPTURED
                || m.playerState(p.getUniqueId()) == PlayerState.DEAD)) e.setCancelled(true);
    }

    @EventHandler
    public void death(PlayerDeathEvent e) {
        Match m = matches.match(e.getEntity());
        if (m == null || m.state() != GameState.IN_GAME) return;
        e.setKeepInventory(false);
        e.getDrops().clear();
        e.setDroppedExp(0);
        m.handleDeath(e.getEntity());
    }

    @EventHandler
    public void respawn(PlayerRespawnEvent e) {
        Match m = matches.match(e.getPlayer());
        if (m != null) m.handleRespawn(e);
    }

    @EventHandler
    public void move(PlayerMoveEvent e) {
        if (e.getTo() == null) return;
        if (e.getFrom().getBlockX() == e.getTo().getBlockX()
                && e.getFrom().getBlockY() == e.getTo().getBlockY()
                && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) return;

        Match m = matches.match(e.getPlayer());
        if (m == null) return;

        // A fuga não depende de clicar em um objetivo; basta alcançar a região configurada.
        if (m.state() == GameState.IN_GAME) m.tryEscape(e.getPlayer());

        if (m.state() != GameState.WAITING && !m.inside(e.getTo())) {
            e.setTo(m.safeLocation());
            e.getPlayer().sendMessage(color(plugin.getConfig().getString("messages.prefix", "")
                    + plugin.getConfig().getString("messages.outside-boundary", "&cVocê não pode sair dos limites.")));
        }
    }

    @EventHandler
    public void breakBlock(BlockBreakEvent e) {
        Match m = matches.matchForWorld(e.getBlock().getWorld());
        if (m == null) return;
        Player p = e.getPlayer();
        if (!m.canModifyBlocks(p) || !plugin.getConfig().getBoolean("settings.allow-thief-block-break", true)) {
            e.setCancelled(true);
            p.sendMessage(color(plugin.getConfig().getString("messages.prefix", "")
                    + plugin.getConfig().getString("messages.block-denied", "&cBloco não permitido.")));
            return;
        }
        m.rollback().record(e.getBlock().getState());
    }

    @EventHandler
    public void placeBlock(BlockPlaceEvent e) {
        Match m = matches.matchForWorld(e.getBlock().getWorld());
        if (m == null) return;
        Player p = e.getPlayer();
        if (!m.canModifyBlocks(p) || !plugin.getConfig().getBoolean("settings.allow-thief-block-place", true)) {
            e.setCancelled(true);
            p.sendMessage(color(plugin.getConfig().getString("messages.prefix", "")
                    + plugin.getConfig().getString("messages.block-denied", "&cBloco não permitido.")));
            return;
        }
        m.rollback().record(e.getBlockReplacedState());
    }

    @EventHandler
    public void explode(EntityExplodeEvent e) {
        Match m = matches.matchForWorld(e.getLocation().getWorld());
        if (m != null && plugin.getConfig().getBoolean("settings.prevent-untracked-world-events", true)) e.setCancelled(true);
    }

    @EventHandler
    public void piston(BlockPistonExtendEvent e) {
        Match m = matches.matchForWorld(e.getBlock().getWorld());
        if (m != null && plugin.getConfig().getBoolean("settings.prevent-untracked-world-events", true)) e.setCancelled(true);
    }

    @EventHandler
    public void piston(BlockPistonRetractEvent e) {
        Match m = matches.matchForWorld(e.getBlock().getWorld());
        if (m != null && plugin.getConfig().getBoolean("settings.prevent-untracked-world-events", true)) e.setCancelled(true);
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
