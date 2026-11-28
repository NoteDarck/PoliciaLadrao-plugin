package br.com.policia.ladrao.player;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class PlayerSnapshot {
    private final Location location;
    private final org.bukkit.inventory.ItemStack[] contents, armor;
    private final int food, level, exp;
    private final float expProgress, health;
    private final GameMode mode;
    public PlayerSnapshot(Player p) { location = p.getLocation().clone(); contents = p.getInventory().getContents(); armor = p.getInventory().getArmorContents(); food = p.getFoodLevel(); level = p.getLevel(); exp = p.getTotalExperience(); expProgress = p.getExp(); health = (float)Math.min(p.getHealth(), p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue()); mode = p.getGameMode(); }
    public void restore(Player p) { p.teleport(location); p.getInventory().setContents(contents); p.getInventory().setArmorContents(armor); p.setFoodLevel(food); p.setLevel(level); p.setTotalExperience(exp); p.setExp(expProgress); p.setHealth(Math.max(1, Math.min(health, p.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue()))); p.setGameMode(mode); p.getActivePotionEffects().forEach(e -> p.removePotionEffect(e.getType())); }
}
