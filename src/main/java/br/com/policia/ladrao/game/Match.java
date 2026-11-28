package br.com.policia.ladrao.game;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.arena.Arena;
import br.com.policia.ladrao.player.PlayerSnapshot;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import java.util.*;
import static br.com.policia.ladrao.game.GameModels.*;

public final class Match {
    private final PoliciaLadraoPlugin plugin; private final Arena arena; private final Map<UUID, Team> teams = new HashMap<>(); private final Map<UUID, PlayerState> states = new HashMap<>(); private final Map<UUID, PlayerSnapshot> snapshots = new HashMap<>(); private final Map<UUID, BukkitTask> captures = new HashMap<>();
    private GameState state = GameState.WAITING; private BukkitTask task; private int seconds;
    public Match(PoliciaLadraoPlugin plugin, Arena arena) { this.plugin = plugin; this.arena = arena; }
    public Arena arena() { return arena; } public GameState state() { return state; } public Collection<UUID> players() { return Collections.unmodifiableSet(teams.keySet()); }
    public boolean contains(UUID id) { return teams.containsKey(id); } public Team team(UUID id) { return teams.get(id); } public PlayerState playerState(UUID id) { return states.get(id); }
    public boolean join(Player p) { if (state != GameState.WAITING || teams.size() >= arena.maxPlayers() || contains(p.getUniqueId()) || !arena.ready()) return false; snapshots.put(p.getUniqueId(), new PlayerSnapshot(p)); teams.put(p.getUniqueId(), teamForNext()); states.put(p.getUniqueId(), PlayerState.ACTIVE); p.getInventory().clear(); p.setGameMode(org.bukkit.GameMode.ADVENTURE); p.teleport(teams.get(p.getUniqueId()) == Team.POLICE ? arena.police() : arena.thief()); p.sendMessage(msg("joined").replace("%arena%", arena.name())); if (teams.size() >= arena.minPlayers()) startCountdown(); return true; }
    private Team teamForNext() { long police = teams.values().stream().filter(t -> t == Team.POLICE).count(); long thief = teams.size() - police; return police <= thief ? Team.POLICE : Team.THIEF; }
    private void startCountdown() { if (state != GameState.WAITING) return; state = GameState.STARTING; seconds = plugin.getConfig().getInt("game.start-countdown-seconds", 15); task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> { if (teams.size() < arena.minPlayers()) { state = GameState.WAITING; task.cancel(); return; } if (seconds <= 0) { begin(); task.cancel(); return; } if (seconds <= 5 || seconds % 5 == 0) broadcast(ChatColor.YELLOW + "Partida começando em " + seconds + "s"); seconds--; }, 0L, 20L); }
    private void begin() { state = GameState.IN_GAME; seconds = plugin.getConfig().getInt("game.duration-seconds", 600); broadcast(msg("match-start")); task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> { if (--seconds <= 0) finish(Team.POLICE); }, 20L, 20L); }
    public void capture(Player police, Player thief) { UUID id = thief.getUniqueId(); if (state != GameState.IN_GAME || team(police.getUniqueId()) != Team.POLICE || team(id) != Team.THIEF || playerState(id) != PlayerState.ACTIVE || captures.containsKey(id)) return; int duration = plugin.getConfig().getInt("game.capture-seconds", 3); police.sendMessage(msg("capture-start").replace("%seconds%", String.valueOf(duration))); captures.put(id, plugin.getServer().getScheduler().runTaskLater(plugin, () -> { captures.remove(id); if (!contains(id) || !thief.isOnline() || !contains(police.getUniqueId()) || thief.getLocation().distanceSquared(police.getLocation()) > 9) { police.sendMessage(msg("capture-cancelled")); return; } states.put(id, PlayerState.CAPTURED); thief.teleport(arena.prison()); thief.setGameMode(org.bukkit.GameMode.ADVENTURE); thief.sendMessage(msg("captured")); if (teams.keySet().stream().filter(u -> team(u) == Team.THIEF).allMatch(u -> playerState(u) == PlayerState.CAPTURED)) finish(Team.POLICE); }, duration * 20L)); }
    public void leave(Player p) { UUID id = p.getUniqueId(); BukkitTask capture = captures.remove(id); if (capture != null) capture.cancel(); teams.remove(id); states.remove(id); PlayerSnapshot snapshot = snapshots.remove(id); if (snapshot != null) snapshot.restore(p); if (state == GameState.STARTING && teams.size() < arena.minPlayers() && task != null) { task.cancel(); state = GameState.WAITING; } }
    public void finish(Team winner) { if (state == GameState.ENDING || state == GameState.RESETTING) return; state = GameState.ENDING; broadcast(winner == Team.POLICE ? msg("match-win-police") : msg("match-win-thief")); if (task != null) task.cancel(); task = plugin.getServer().getScheduler().runTaskLater(plugin, () -> { state = GameState.RESETTING; new ArrayList<>(players()).forEach(id -> { Player p = plugin.getServer().getPlayer(id); if (p != null) leave(p); }); state = GameState.WAITING; }, 100L); }
    public void shutdown() { if (task != null) task.cancel(); captures.values().forEach(BukkitTask::cancel); new ArrayList<>(players()).forEach(id -> { Player p = plugin.getServer().getPlayer(id); if (p != null) leave(p); }); }
    private void broadcast(String text) { players().stream().map(plugin.getServer()::getPlayer).filter(Objects::nonNull).forEach(p -> p.sendMessage(text)); }
    private String msg(String key) { return ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("messages.prefix", "") + plugin.getConfig().getString("messages." + key, key)); }
}
