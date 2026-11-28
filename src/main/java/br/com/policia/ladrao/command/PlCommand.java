package br.com.policia.ladrao.command;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.arena.*;
import br.com.policia.ladrao.game.*;
import org.bukkit.ChatColor; import org.bukkit.command.*; import org.bukkit.entity.Player;
import java.util.*; import static br.com.policia.ladrao.game.GameModels.*;

public final class PlCommand implements CommandExecutor, TabCompleter {
    private final PoliciaLadraoPlugin plugin; private final ArenaManager arenas; private final MatchManager matches;
    public PlCommand(PoliciaLadraoPlugin p, ArenaManager a, MatchManager m) { plugin=p; arenas=a; matches=m; }
    private void send(CommandSender s, String text) { s.sendMessage(ChatColor.translateAlternateColorCodes('&', plugin.getConfig().getString("messages.prefix", "") + text)); }
    private boolean player(CommandSender s) { if (!(s instanceof Player)) { send(s, "&cApenas jogadores podem usar este comando."); return false; } return true; }
    @Override public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (a.length == 0 || a[0].equalsIgnoreCase("ajuda")) { send(s, "&e/pl entrar [arena] &7| &e/pl sair &7| &e/pl status &7| &e/pl arenas"); if (s.hasPermission("policialadrao.admin")) send(s, "&e/pl admin <criararena|removerarena|set...|iniciar|parar|reload>"); return true; }
        if (a[0].equalsIgnoreCase("admin")) return admin(s, a);
        if (!player(s)) return true; Player p=(Player)s;
        switch (a[0].toLowerCase(Locale.ROOT)) {
            case "entrar" -> { if (!p.hasPermission("policialadrao.entrar")) { send(s,"&cSem permissão."); return true; } Arena ar=a.length>1?arenas.get(a[1]):arenas.all().stream().findFirst().orElse(null); if (ar==null || !matches.join(p,ar)) send(s,"&cNão foi possível entrar. Confira a arena, o estado e a lotação."); }
            case "sair" -> { matches.leave(p); send(s,"&eVocê saiu da partida."); }
            case "arenas" -> { send(s,"&eArenas: " + arenas.all().stream().map(x -> x.name()+ (x.ready()?"":" (incompleta)")).toList()); }
            case "status" -> { Match m=matches.match(p); send(s,m==null?"&7Você não está em uma partida.":"&eArena: &f"+m.arena().name()+" &7| Estado: &f"+m.state()+" &7| Equipe: &f"+m.team(p.getUniqueId()).label()); }
            default -> send(s,"&cComando desconhecido. Use /pl ajuda.");
        } return true;
    }
    private boolean admin(CommandSender s, String[] a) { if (!s.hasPermission("policialadrao.admin")) { send(s,"&cSem permissão."); return true; } if (a.length<2) { send(s,"&cUse /pl admin ajuda."); return true; } if (a[1].equalsIgnoreCase("reload")) { plugin.reloadConfig(); arenas.load(); send(s,"&aConfiguração recarregada."); return true; } if (a[1].equalsIgnoreCase("criararena") && a.length>2) { send(s, arenas.get(a[2])==null?"&aArena criada.":"&cEssa arena já existe."); if (arenas.get(a[2])==null) arenas.create(a[2]); return true; } if (a[1].equalsIgnoreCase("removerarena") && a.length>2) { send(s, arenas.remove(a[2])?"&aArena removida.":"&cArena não encontrada."); return true; } if (!(s instanceof Player p) || a.length<3) { send(s,"&cUse /pl admin <ação> <arena>."); return true; } Arena ar=arenas.get(a[2]); if (ar==null) { send(s,"&cArena não encontrada."); return true; } if (a[1].startsWith("set")) { ar.set(a[1].substring(3).toLowerCase(Locale.ROOT), p.getLocation()); arenas.save(); send(s,"&aPonto configurado."); } else if (a[1].equalsIgnoreCase("iniciar")) matches.match(ar); else if (a[1].equalsIgnoreCase("parar")) matches.match(ar).finish(Team.POLICE); else send(s,"&cAção administrativa desconhecida."); return true; }
    @Override public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) { if (a.length==1) return List.of("entrar","sair","status","arenas","ajuda","admin").stream().filter(x->x.startsWith(a[0].toLowerCase())).toList(); if (a.length==2 && a[0].equalsIgnoreCase("entrar")) return arenas.all().stream().map(Arena::name).toList(); return Collections.emptyList(); }
}
