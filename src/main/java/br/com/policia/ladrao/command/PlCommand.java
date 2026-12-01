package br.com.policia.ladrao.command;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.arena.Arena;
import br.com.policia.ladrao.arena.ArenaManager;
import br.com.policia.ladrao.game.Match;
import br.com.policia.ladrao.game.MatchManager;
import br.com.policia.ladrao.game.GameModels.Team;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class PlCommand implements CommandExecutor, TabCompleter {
    private final PoliciaLadraoPlugin plugin;
    private final ArenaManager arenas;
    private final MatchManager matches;

    public PlCommand(PoliciaLadraoPlugin plugin, ArenaManager arenas, MatchManager matches) {
        this.plugin = plugin;
        this.arenas = arenas;
        this.matches = matches;
    }

    private void send(CommandSender sender, String text) {
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("messages.prefix", "") + text));
    }

    private boolean player(CommandSender sender) {
        if (!(sender instanceof Player)) {
            send(sender, "&cApenas jogadores podem usar este comando.");
            return false;
        }
        return true;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("ajuda")) {
            send(sender, "&e/pl entrar [arena] &7| &e/pl sair &7| &e/pl estatisticas &7| &e/pl espectador <arena>");
            send(sender, "&e/pl status &7| &e/pl arenas");
            if (sender.hasPermission("policialadrao.admin")) {
                send(sender, "&e/pl admin criararena|removerarena|info|set...|iniciar|parar|reload");
            }
            return true;
        }

        if (args[0].equalsIgnoreCase("admin")) return admin(sender, args);
        if (!player(sender)) return true;
        Player player = (Player) sender;

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "entrar" -> {
                Arena arena = args.length > 1 ? arenas.get(args[1])
                        : arenas.all().stream().filter(Arena::ready).findFirst().orElse(null);
                if (arena == null || !player.hasPermission("policialadrao.entrar") || !matches.join(player, arena)) {
                    send(sender, "&cNão foi possível entrar. Confira arena, pontos, estado e lotação.");
                }
            }
            case "espectador", "spectar" -> {
                Arena arena = args.length > 1 ? arenas.get(args[1])
                        : arenas.all().stream().findFirst().orElse(null);
                if (arena == null || !player.hasPermission("policialadrao.espectador")
                        || !matches.joinSpectator(player, arena)) {
                    send(sender, "&cNão foi possível entrar como espectador.");
                }
            }
            case "estatisticas", "estatística", "stats", "livro" -> {
                Match match = matches.match(player);
                if (match == null) {
                    send(sender, "&cO livro de estatísticas só pode ser usado dentro de uma arena.");
                } else {
                    plugin.statsBook().open(player, match);
                }
            }
            case "sair" -> {
                matches.leave(player);
                send(sender, "&eVocê saiu da partida.");
            }
            case "arenas" -> {
                for (Arena arena : arenas.all()) {
                    send(sender, "&e" + arena.name() + " &7pronta=" + arena.ready()
                            + " &7objetivos=" + arena.objectives().size());
                }
            }
            case "status" -> {
                Match match = matches.match(player);
                send(sender, match == null ? "&7Você não está em uma partida."
                        : "&eArena: &f" + match.arena().name() + " &7| Estado: &f" + match.state()
                        + " &7| Equipe: &f" + (match.team(player.getUniqueId()) == null
                        ? "ESPECTADOR" : match.team(player.getUniqueId()).label()));
            }
            default -> send(sender, "&cComando desconhecido. Use /pl ajuda.");
        }
        return true;
    }

    private boolean admin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("policialadrao.admin")) {
            send(sender, "&cSem permissão.");
            return true;
        }
        if (args.length < 2) {
            send(sender, "&cUse /pl admin ajuda.");
            return true;
        }
        String operation = args[1].toLowerCase(Locale.ROOT);
        if (operation.equals("reload")) {
            plugin.reloadConfig();
            plugin.items().reloadFromDisk();
            arenas.load();
            send(sender, "&aConfiguração recarregada.");
            return true;
        }
        if (operation.equals("criararena") && args.length > 2) {
            if (arenas.get(args[2]) == null) {
                arenas.create(args[2]);
                send(sender, "&aArena criada.");
            } else send(sender, "&cEssa arena já existe.");
            return true;
        }
        if (operation.equals("removerarena") && args.length > 2) {
            send(sender, arenas.remove(args[2]) ? "&aArena removida." : "&cArena não encontrada.");
            return true;
        }
        if (args.length < 3) {
            send(sender, "&cUse /pl admin " + operation + " <arena>.");
            return true;
        }
        Arena arena = arenas.get(args[2]);
        if (arena == null) {
            send(sender, "&cArena não encontrada.");
            return true;
        }
        if (operation.equals("info")) {
            send(sender, "&eArena &f" + arena.name() + " &7pronta=" + arena.ready()
                    + " mundo=" + arena.world() + " limites=" + (arena.pos1() != null && arena.pos2() != null)
                    + " objetivos=" + arena.objectives().keySet());
            return true;
        }
        if (operation.equals("iniciar")) {
            matches.match(arena).startByAdmin();
            send(sender, "&a" + plugin.getConfig().getString("messages.admin-started", "Partida iniciada."));
            return true;
        }
        if (operation.equals("parar")) {
            matches.match(arena).finish(Team.POLICE);
            send(sender, "&e" + plugin.getConfig().getString("messages.admin-stopped", "Partida encerrada."));
            return true;
        }
        if (!(sender instanceof Player player)) {
            send(sender, "&cEste ponto exige um jogador.");
            return true;
        }
        if (operation.startsWith("set")) {
            String point = switch (operation) {
                case "setpolicia" -> "policia";
                case "setladrao" -> "ladrao";
                case "setprisao" -> "prisao";
                case "setfuga" -> "fuga";
                case "setpos1" -> "pos1";
                case "setpos2" -> "pos2";
                default -> operation.substring(3);
            };
            try {
                arena.set(point, player.getLocation());
                arenas.save();
                send(sender, "&aPonto " + point + " configurado.");
            } catch (IllegalArgumentException exception) {
                send(sender, "&cPonto inválido. Use lobby, policia, ladrao, prisao, fuga, pos1, pos2 ou objetivo1.");
            }
        } else send(sender, "&cAção administrativa desconhecida.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("entrar", "sair", "estatisticas", "stats", "livro", "espectador",
                    "status", "arenas", "ajuda", "admin").stream()
                    .filter(value -> value.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("entrar")) {
            return arenas.all().stream().map(Arena::name).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("admin")) {
            return Arrays.asList("criararena", "removerarena", "info", "setlobby", "setpolicia",
                    "setladrao", "setprisao", "setfuga", "setpos1", "setpos2", "iniciar", "parar", "reload");
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("admin")) {
            return arenas.all().stream().map(Arena::name).toList();
        }
        return Collections.emptyList();
    }
}
