package br.com.policia.ladrao.game;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.arena.Arena;
import br.com.policia.ladrao.player.PlayerSnapshot;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

import static br.com.policia.ladrao.game.GameModels.*;

/** Uma partida independente; toda transição de estado deve passar por esta classe. */
public final class Match {
    private final PoliciaLadraoPlugin plugin;
    private final Arena arena;
    private final Map<UUID, Team> teams = new HashMap<>();
    private final Map<UUID, PlayerState> states = new HashMap<>();
    private final Map<UUID, PlayerSnapshot> snapshots = new HashMap<>();
    private final Map<UUID, PlayerSnapshot> spectatorSnapshots = new HashMap<>();
    private final Map<UUID, BukkitTask> captures = new HashMap<>();
    private final Map<UUID, BukkitTask> rescues = new HashMap<>();
    private final Set<UUID> pendingRespawns = new HashSet<>();
    private final WorldRollback rollback = new WorldRollback();
    private final Set<String> completedObjectives = new HashSet<>();
    private final Set<UUID> fugitives = new HashSet<>();
    private final ScoreboardService scoreboard = new ScoreboardService();

    private GameState state = GameState.WAITING;
    private BukkitTask task;
    private int seconds;

    public Match(PoliciaLadraoPlugin plugin, Arena arena) {
        this.plugin = plugin;
        this.arena = arena;
    }

    public Arena arena() { return arena; }
    public GameState state() { return state; }
    public Collection<UUID> players() { return Collections.unmodifiableSet(teams.keySet()); }
    public Collection<UUID> spectators() { return Collections.unmodifiableSet(spectatorSnapshots.keySet()); }
    public boolean contains(UUID id) { return teams.containsKey(id); }
    public boolean containsSpectator(UUID id) { return spectatorSnapshots.containsKey(id); }
    public Team team(UUID id) { return teams.get(id); }
    public PlayerState playerState(UUID id) { return states.get(id); }
    public WorldRollback rollback() { return rollback; }
    public int seconds() { return seconds; }
    public Set<String> completedObjectives() { return Collections.unmodifiableSet(completedObjectives); }
    public int fugitives() { return fugitives.size(); }
    public int countTeam(Team wanted) { return (int) teams.values().stream().filter(team -> team == wanted).count(); }
    public int countState(PlayerState wanted) { return (int) states.values().stream().filter(state -> state == wanted).count(); }

    public boolean join(Player p) {
        if (state != GameState.WAITING || teams.size() >= arena.maxPlayers()
                || contains(p.getUniqueId()) || containsSpectator(p.getUniqueId()) || !arena.ready()) return false;

        UUID id = p.getUniqueId();
        snapshots.put(id, new PlayerSnapshot(p));
        Team team = teamForNext();
        teams.put(id, team);
        states.put(id, team == Team.THIEF ? PlayerState.PRISONER : PlayerState.ACTIVE);

        if (plugin.getConfig().getBoolean("settings.clear-inventory-on-join", true)) p.getInventory().clear();
        p.setGameMode(GameMode.ADVENTURE);
        p.teleport(team == Team.POLICE ? arena.police() : arena.thief());
        plugin.statsBook().give(p, this);
        p.sendMessage(msg("joined").replace("%arena%", arena.name()));
        if (team == Team.THIEF) p.sendMessage(msg("joined-as-prisoner"));
        if (teams.size() >= arena.minPlayers()) startCountdown();
        return true;
    }

    public boolean joinSpectator(Player p) {
        if (state == GameState.WAITING || state == GameState.STARTING
                || !plugin.getConfig().getBoolean("spectator-settings.enabled", true)
                || !plugin.getConfig().getBoolean("spectator-settings.allow-join-during-game", true)
                || spectatorSnapshots.size() >= plugin.getConfig().getInt("spectator-settings.max-spectators-per-arena", 20)
                || contains(p.getUniqueId()) || containsSpectator(p.getUniqueId())) return false;
        spectatorSnapshots.put(p.getUniqueId(), new PlayerSnapshot(p));
        p.getInventory().clear();
        p.setGameMode(GameMode.SPECTATOR);
        p.teleport(arena.lobby());
        plugin.statsBook().give(p, this);
        p.sendMessage(msg("spectator-joined"));
        return true;
    }

    private Team teamForNext() {
        long police = teams.values().stream().filter(t -> t == Team.POLICE).count();
        return police <= teams.size() - police ? Team.POLICE : Team.THIEF;
    }

    private void startCountdown() {
        if (state != GameState.WAITING) return;
        state = GameState.STARTING;
        seconds = plugin.getConfig().getInt("game.start-countdown-seconds", 15);
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            if (teams.size() < arena.minPlayers()) {
                state = GameState.WAITING;
                task.cancel();
                return;
            }
            if (seconds <= 0) {
                begin();
                task.cancel();
                return;
            }
            if (seconds <= 5 || seconds % 5 == 0) broadcast(ChatColor.YELLOW + "Partida começando em " + seconds + "s");
            seconds--;
        }, 0L, 20L);
    }

    public void startByAdmin() {
        if (state == GameState.WAITING && teams.size() >= arena.minPlayers()) startCountdown();
    }

    private void begin() {
        state = GameState.IN_GAME;
        seconds = plugin.getConfig().getInt("game.duration-seconds", 600);
        for (UUID id : teams.keySet()) {
            Player p = plugin.getServer().getPlayer(id);
            if (p == null) continue;
            p.getInventory().clear();
            if (team(id) == Team.POLICE) {
                states.put(id, PlayerState.ACTIVE);
                p.setGameMode(GameMode.ADVENTURE);
                plugin.items().give(p, "police-bow");
                plugin.items().give(p, "police-arrow");
            } else {
                // O ladrão começa preso, mas pode usar qualquer rota ou mecanismo do mapa.
                states.put(id, PlayerState.PRISONER);
                p.setGameMode(GameMode.SURVIVAL);
                plugin.items().give(p, "thief-tool");
            }
            plugin.statsBook().give(p, this);
        }
        broadcast(msg("match-start"));
        broadcast(msg("free-escape"));
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            scoreboard.update(this, seconds, arena.objectives().size(), completedObjectives.size(), fugitives.size());
            if (--seconds <= 0) finish(Team.POLICE);
        }, 20L, 20L);
    }

    public boolean canModifyBlocks(Player p) {
        PlayerState current = playerState(p.getUniqueId());
        return state == GameState.IN_GAME && contains(p.getUniqueId())
                && team(p.getUniqueId()) == Team.THIEF
                && (current == PlayerState.PRISONER || current == PlayerState.ACTIVE);
    }

    public void capture(Player police, Player thief) {
        UUID id = thief.getUniqueId();
        PlayerState current = playerState(id);
        if (state != GameState.IN_GAME || team(police.getUniqueId()) != Team.POLICE
                || team(id) != Team.THIEF || (current != PlayerState.ACTIVE && current != PlayerState.PRISONER)
                || captures.containsKey(id)) return;

        int duration = plugin.getConfig().getInt("game.capture-seconds", 3);
        police.sendMessage(msg("capture-start").replace("%seconds%", String.valueOf(duration)));
        captures.put(id, plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            captures.remove(id);
            if (!contains(id) || !thief.isOnline() || !contains(police.getUniqueId())
                    || thief.getLocation().distanceSquared(police.getLocation()) > 9) {
                police.sendMessage(msg("capture-cancelled"));
                return;
            }
            states.put(id, PlayerState.CAPTURED);
            thief.teleport(arena.prison());
            thief.setGameMode(GameMode.ADVENTURE);
            thief.sendMessage(msg("captured"));
            checkPoliceWin();
        }, duration * 20L));
    }

    public void rescue(Player rescuer, Player target) {
        UUID id = target.getUniqueId();
        if (state != GameState.IN_GAME || team(rescuer.getUniqueId()) != Team.THIEF
                || team(id) != Team.THIEF || playerState(id) != PlayerState.CAPTURED
                || rescues.containsKey(id)) return;

        int duration = plugin.getConfig().getInt("game.rescue-seconds", 5);
        rescuer.sendMessage(msg("rescue-start").replace("%seconds%", String.valueOf(duration)));
        rescues.put(id, plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            rescues.remove(id);
            if (!rescuer.isOnline() || !target.isOnline() || rescuer.getLocation().distanceSquared(target.getLocation()) > 16) return;
            states.put(id, PlayerState.ACTIVE);
            target.teleport(arena.thief());
            target.setGameMode(GameMode.SURVIVAL);
            plugin.items().give(target, "thief-tool");
            target.sendMessage(msg("rescued"));
        }, duration * 20L));
    }

    public void activateObjective(Player p, Location location) {
        if (!canModifyBlocks(p) || arena.objectives().isEmpty()) return;
        String id = arena.objectiveAt(location);
        if (id == null || completedObjectives.contains(id)) return;
        completedObjectives.add(id);
        broadcast(msg("objective-complete").replace("%objective%", id));
    }

    /** A fuga é livre por padrão: objetivos podem existir, mas não bloqueiam a região de escape. */
    public void tryEscape(Player p) {
        PlayerState current = playerState(p.getUniqueId());
        if (state != GameState.IN_GAME || team(p.getUniqueId()) != Team.THIEF
                || (current != PlayerState.ACTIVE && current != PlayerState.PRISONER)
                || !arena.inEscape(p.getLocation())) return;

        boolean required = plugin.getConfig().getBoolean("game.escape-requires-objectives", false);
        if (required && completedObjectives.size() < arena.objectives().size()) {
            p.sendMessage(ChatColor.RED + "Você ainda precisa concluir todos os objetivos.");
            return;
        }
        fugitives.add(p.getUniqueId());
        states.put(p.getUniqueId(), PlayerState.FUGITIVE);
        p.sendMessage(msg("escaped").replace("%player%", p.getName()));
        broadcast(msg("escaped").replace("%player%", p.getName()));
        if (fugitives.size() >= arena.minFugitives()) finish(Team.THIEF);
    }

    public void handleDeath(Player p) {
        if (!contains(p.getUniqueId()) || state != GameState.IN_GAME) return;
        UUID id = p.getUniqueId();
        pendingRespawns.add(id);
        if (team(id) == Team.THIEF) {
            states.put(id, PlayerState.CAPTURED);
            p.sendMessage(msg("death-prison"));
            checkPoliceWin();
        } else {
            states.put(id, PlayerState.DEAD);
        }
    }

    public void handleRespawn(PlayerRespawnEvent event) {
        Player p = event.getPlayer();
        UUID id = p.getUniqueId();
        if (!pendingRespawns.remove(id) || !contains(id)) return;
        boolean thief = team(id) == Team.THIEF;
        event.setRespawnLocation(thief ? arena.prison() : arena.police());
        states.put(id, thief ? PlayerState.CAPTURED : PlayerState.ACTIVE);
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (!p.isOnline() || !contains(id) || state != GameState.IN_GAME) return;
            p.setGameMode(GameMode.ADVENTURE);
            if (!thief) {
                p.getInventory().clear();
                plugin.items().give(p, "police-bow");
                plugin.items().give(p, "police-arrow");
            }
            plugin.statsBook().give(p, this);
        });
    }

    private void checkPoliceWin() {
        boolean allCaptured = teams.keySet().stream()
                .filter(id -> team(id) == Team.THIEF)
                .allMatch(id -> playerState(id) == PlayerState.CAPTURED || playerState(id) == PlayerState.FUGITIVE);
        if (allCaptured && fugitives.isEmpty()) finish(Team.POLICE);
    }

    public boolean inside(Location l) { return arena.inside(l); }
    public Location safeLocation() { return arena.lobby(); }

    public void leave(Player p) {
        UUID id = p.getUniqueId();
        BukkitTask capture = captures.remove(id);
        if (capture != null) capture.cancel();
        BukkitTask rescue = rescues.remove(id);
        if (rescue != null) rescue.cancel();
        pendingRespawns.remove(id);

        PlayerSnapshot snap = spectatorSnapshots.remove(id);
        if (snap != null) {
            snap.restore(p);
            scoreboard.clear(this);
            return;
        }
        teams.remove(id);
        states.remove(id);
        fugitives.remove(id);
        PlayerSnapshot snapshot = snapshots.remove(id);
        if (snapshot != null && plugin.getConfig().getBoolean("settings.restore-players-after-game", true)) snapshot.restore(p);
        if (teams.isEmpty()) {
            restoreWorld();
            if (task != null) { task.cancel(); task = null; }
            state = GameState.WAITING;
            scoreboard.clear(this);
        } else if (state == GameState.STARTING && teams.size() < arena.minPlayers() && task != null) {
            task.cancel();
            state = GameState.WAITING;
        }
    }

    public void finish(Team winner) {
        if (state == GameState.ENDING || state == GameState.RESETTING) return;
        state = GameState.ENDING;
        broadcast(winner == Team.POLICE ? msg("match-win-police") : msg("match-win-thief"));
        if (task != null) task.cancel();
        task = plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            state = GameState.RESETTING;
            restoreWorld();
            new ArrayList<>(players()).forEach(id -> {
                Player p = plugin.getServer().getPlayer(id);
                if (p != null) leave(p);
            });
            new ArrayList<>(spectators()).forEach(id -> {
                Player p = plugin.getServer().getPlayer(id);
                if (p != null) leave(p);
            });
            state = GameState.WAITING;
        }, 100L);
    }

    private void restoreWorld() {
        if (plugin.getConfig().getBoolean("settings.restore-world-after-game", true) && rollback.size() > 0) {
            rollback.restore();
            broadcast(msg("block-restored"));
        }
    }

    public void shutdown() {
        if (task != null) task.cancel();
        captures.values().forEach(BukkitTask::cancel);
        rescues.values().forEach(BukkitTask::cancel);
        restoreWorld();
        new ArrayList<>(players()).forEach(id -> {
            Player p = plugin.getServer().getPlayer(id);
            if (p != null) leave(p);
        });
        new ArrayList<>(spectators()).forEach(id -> {
            Player p = plugin.getServer().getPlayer(id);
            if (p != null) leave(p);
        });
    }

    private void broadcast(String text) {
        players().stream().map(plugin.getServer()::getPlayer).filter(Objects::nonNull).forEach(p -> p.sendMessage(text));
    }

    private String msg(String key) {
        return ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("messages.prefix", "")
                        + plugin.getConfig().getString("messages." + key, key));
    }
}
