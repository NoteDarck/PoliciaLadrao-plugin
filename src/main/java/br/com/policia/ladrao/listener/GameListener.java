package br.com.policia.ladrao.listener;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.game.*;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.*;
import static br.com.policia.ladrao.game.GameModels.*;

public final class GameListener implements Listener {
    private final PoliciaLadraoPlugin plugin; private final MatchManager matches;
    public GameListener(PoliciaLadraoPlugin plugin,MatchManager matches){this.plugin=plugin;this.matches=matches;}
    @EventHandler public void quit(PlayerQuitEvent e){matches.leave(e.getPlayer());}
    @EventHandler public void interact(PlayerInteractEntityEvent e){if(!(e.getRightClicked() instanceof Player target))return;Player source=e.getPlayer();Match m=matches.match(source);if(m==null)return;if(m.team(source.getUniqueId())==Team.POLICE&&m.team(target.getUniqueId())==Team.THIEF&&source.isSneaking()){e.setCancelled(true);m.capture(source,target);}else if(m.team(source.getUniqueId())==Team.THIEF&&m.playerState(target.getUniqueId())==PlayerState.CAPTURED&&source.isSneaking()){e.setCancelled(true);m.rescue(source,target);}}
    @EventHandler public void interactBlock(PlayerInteractEvent e){if(e.getClickedBlock()==null)return;Match m=matches.match(e.getPlayer());if(m==null)return;if(e.getAction().isRightClick()){m.activateObjective(e.getPlayer(),e.getClickedBlock().getLocation());m.tryEscape(e.getPlayer());}}
    @EventHandler public void damage(EntityDamageEvent e){if(!(e.getEntity() instanceof Player p))return;Match m=matches.match(p);if(m!=null&&m.state()!=GameState.IN_GAME)e.setCancelled(true);if(m!=null&&m.playerState(p.getUniqueId())==PlayerState.CAPTURED)e.setCancelled(true);}
    @EventHandler public void move(PlayerMoveEvent e){if(e.getTo()==null||e.getFrom().getBlockX()==e.getTo().getBlockX()&&e.getFrom().getBlockY()==e.getTo().getBlockY()&&e.getFrom().getBlockZ()==e.getTo().getBlockZ())return;Match m=matches.match(e.getPlayer());if(m!=null&&m.state()!=GameState.WAITING&&!m.inside(e.getTo())){e.setTo(m.safeLocation());e.getPlayer().sendMessage(color(plugin.getConfig().getString("messages.prefix","")+plugin.getConfig().getString("messages.outside-boundary","&cVocê não pode sair dos limites.")));}}
    @EventHandler public void breakBlock(BlockBreakEvent e){Match m=matches.matchForWorld(e.getBlock().getWorld());if(m==null)return;Player p=e.getPlayer();if(!m.canModifyBlocks(p)||!plugin.getConfig().getBoolean("settings.allow-thief-block-break",true)){e.setCancelled(true);p.sendMessage(color(plugin.getConfig().getString("messages.prefix","")+plugin.getConfig().getString("messages.block-denied","&cBloco não permitido.")));return;}m.rollback().record(e.getBlock().getState());}
    @EventHandler public void placeBlock(BlockPlaceEvent e){Match m=matches.matchForWorld(e.getBlock().getWorld());if(m==null)return;Player p=e.getPlayer();if(!m.canModifyBlocks(p)||!plugin.getConfig().getBoolean("settings.allow-thief-block-place",true)){e.setCancelled(true);p.sendMessage(color(plugin.getConfig().getString("messages.prefix","")+plugin.getConfig().getString("messages.block-denied","&cBloco não permitido.")));return;}m.rollback().record(e.getBlockReplacedState());}
    @EventHandler public void explode(EntityExplodeEvent e){Match m=matches.matchForWorld(e.getLocation().getWorld());if(m!=null&&plugin.getConfig().getBoolean("settings.prevent-untracked-world-events",true))e.setCancelled(true);}
    @EventHandler public void piston(BlockPistonExtendEvent e){Match m=matches.matchForWorld(e.getBlock().getWorld());if(m!=null&&plugin.getConfig().getBoolean("settings.prevent-untracked-world-events",true))e.setCancelled(true);}
    @EventHandler public void piston(BlockPistonRetractEvent e){Match m=matches.matchForWorld(e.getBlock().getWorld());if(m!=null&&plugin.getConfig().getBoolean("settings.prevent-untracked-world-events",true))e.setCancelled(true);}
    private String color(String text){return ChatColor.translateAlternateColorCodes('&',text);}
}
