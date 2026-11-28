package br.com.policia.ladrao.game;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import java.util.*;
import static br.com.policia.ladrao.game.GameModels.*;

public final class ScoreboardService {
    public void update(Match m,int seconds,int objectives,int completed,int fugitives){for(UUID id:m.players()){Player p=Bukkit.getPlayer(id);if(p==null)continue;Scoreboard b=Bukkit.getScoreboardManager().getNewScoreboard();Objective o=b.registerNewObjective("pl","dummy",ChatColor.GOLD+"Polícia & Ladrão");o.setDisplaySlot(DisplaySlot.SIDEBAR);int n=8;o.getScore(ChatColor.GRAY+"Arena: "+m.arena().name()).setScore(n--);o.getScore(ChatColor.YELLOW+"Estado: "+m.state()).setScore(n--);o.getScore(ChatColor.WHITE+"Tempo: "+format(seconds)).setScore(n--);o.getScore(ChatColor.BLUE+"Policiais: "+count(m,Team.POLICE)).setScore(n--);o.getScore(ChatColor.RED+"Ladrões: "+count(m,Team.THIEF)).setScore(n--);o.getScore(ChatColor.DARK_RED+"Presos: "+countState(m,PlayerState.CAPTURED)).setScore(n--);o.getScore(ChatColor.GREEN+"Fugitivos: "+fugitives).setScore(n--);if(objectives>0)o.getScore(ChatColor.AQUA+"Objetivos: "+completed+"/"+objectives).setScore(n--);p.setScoreboard(b);}}
    public void clear(Match m){Scoreboard main=Bukkit.getScoreboardManager().getMainScoreboard();m.players().stream().map(Bukkit::getPlayer).filter(Objects::nonNull).forEach(p->p.setScoreboard(main));}
    private int count(Match m,Team t){return(int)m.players().stream().filter(id->m.team(id)==t).count();} private int countState(Match m,PlayerState s){return(int)m.players().stream().filter(id->m.playerState(id)==s).count();} private String format(int s){return String.format("%02d:%02d",Math.max(0,s)/60,Math.max(0,s)%60);}
}
