package br.com.policia.ladrao.arena;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import java.util.Objects;

public final class Arena {
    private final String name; private String world; private Location lobby, police, thief, prison, escape; private int minPlayers, maxPlayers;
    public Arena(String name, int minPlayers, int maxPlayers) { this.name=name; this.minPlayers=minPlayers; this.maxPlayers=maxPlayers; }
    public String name(){return name;} public String world(){return world;} public Location lobby(){return lobby;} public Location police(){return police;} public Location thief(){return thief;} public Location prison(){return prison;} public Location escape(){return escape;} public int minPlayers(){return minPlayers;} public int maxPlayers(){return maxPlayers;}
    public void set(String type, Location location) { if(location==null||location.getWorld()==null)return; world=location.getWorld().getName(); switch(type){case "lobby"->lobby=location;case "police","policia"->police=location;case "thief","ladrao"->thief=location;case "prison","prisao"->prison=location;case "escape","fuga"->escape=location;default->throw new IllegalArgumentException("Ponto desconhecido: "+type);} }
    public boolean ready(){return lobby!=null&&police!=null&&thief!=null&&prison!=null;}
    public void save(FileConfiguration c){String p="arenas."+name+".";c.set(p+"world",world);c.set(p+"min-players",minPlayers);c.set(p+"max-players",maxPlayers);saveLocation(c,p+"lobby",lobby);saveLocation(c,p+"police",police);saveLocation(c,p+"thief",thief);saveLocation(c,p+"prison",prison);saveLocation(c,p+"escape",escape);}
    private void saveLocation(FileConfiguration c,String p,Location l){if(l==null)return;c.set(p+".world",l.getWorld().getName());c.set(p+".x",l.getX());c.set(p+".y",l.getY());c.set(p+".z",l.getZ());c.set(p+".yaw",l.getYaw());c.set(p+".pitch",l.getPitch());}
    public static Arena load(String name,ConfigurationSection s){if(s==null)return null;Arena a=new Arena(name,s.getInt("min-players",2),s.getInt("max-players",16));a.world=s.getString("world");a.lobby=location(s,"lobby");a.police=location(s,"police");a.thief=location(s,"thief");a.prison=location(s,"prison");a.escape=location(s,"escape");return a;}
    private static Location location(ConfigurationSection root,String key){ConfigurationSection s=root.getConfigurationSection(key);if(s==null||s.getString("world")==null)return null;var w=Objects.requireNonNull(org.bukkit.Bukkit.getWorld(s.getString("world")));return new Location(w,s.getDouble("x"),s.getDouble("y"),s.getDouble("z"),(float)s.getDouble("yaw"),(float)s.getDouble("pitch"));}
}
