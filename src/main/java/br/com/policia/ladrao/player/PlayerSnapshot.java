package br.com.policia.ladrao.player;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scoreboard.Scoreboard;
import java.util.ArrayList;
import java.util.List;

public final class PlayerSnapshot {
    private final Location location; private final org.bukkit.inventory.ItemStack[] contents,armor; private final int food,level,totalExperience,fireTicks; private final float expProgress,health,saturation,exhaustion; private final GameMode mode; private final boolean allowFlight,flying; private final List<PotionEffect> effects; private final Scoreboard scoreboard;
    public PlayerSnapshot(Player p){location=p.getLocation().clone();contents=p.getInventory().getContents().clone();armor=p.getInventory().getArmorContents().clone();food=p.getFoodLevel();saturation=p.getSaturation();exhaustion=p.getExhaustion();level=p.getLevel();totalExperience=p.getTotalExperience();expProgress=p.getExp();fireTicks=p.getFireTicks();health=(float)Math.min(p.getHealth(),p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue());mode=p.getGameMode();allowFlight=p.getAllowFlight();flying=p.isFlying();effects=new ArrayList<>(p.getActivePotionEffects());scoreboard=p.getScoreboard();}
    public void restore(Player p){p.teleport(location);p.getInventory().setContents(contents);p.getInventory().setArmorContents(armor);p.setFoodLevel(food);p.setSaturation(saturation);p.setExhaustion(exhaustion);p.setLevel(level);p.setTotalExperience(totalExperience);p.setExp(expProgress);p.setFireTicks(fireTicks);p.setGameMode(mode);p.setAllowFlight(allowFlight);p.setFlying(allowFlight&&flying);p.getActivePotionEffects().forEach(e->p.removePotionEffect(e.getType()));effects.forEach(p::addPotionEffect);p.setScoreboard(scoreboard);p.setHealth(Math.max(1,Math.min(health,p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue())));}
}
