package br.com.policia.ladrao.player;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.io.File;
import java.util.Locale;

public final class ItemManager {
    private final PoliciaLadraoPlugin plugin; private final NamespacedKey idKey; private FileConfiguration config;
    public ItemManager(PoliciaLadraoPlugin plugin) { this.plugin=plugin; idKey=new NamespacedKey(plugin,"policia-item"); reload(); }
    public void reload() { File file=new File(plugin.getDataFolder(),"items.yml"); if(!file.exists()) plugin.saveResource("items.yml",false); config=YamlConfiguration.loadConfiguration(file); }
    public ItemStack create(String id) { String p="items."+id; if(!config.getBoolean(p+".enabled",false)) return null; Material m=Material.matchMaterial(config.getString(p+".material","STONE")); if(m==null)return null; ItemStack item=new ItemStack(m,Math.max(1,Math.min(m.getMaxStackSize(),config.getInt(p+".amount",1)))); ItemMeta meta=item.getItemMeta(); if(meta==null)return item; String name=config.getString(p+".name"); if(name!=null)meta.setDisplayName(color(name)); var lore=config.getStringList(p+".lore"); if(!lore.isEmpty())meta.setLore(lore.stream().map(this::color).toList()); ConfigurationSection ench=config.getConfigurationSection(p+".enchantments"); if(ench!=null)for(String key:ench.getKeys(false)){Enchantment e=Enchantment.getByName(key.toUpperCase(Locale.ROOT));if(e!=null)meta.addEnchant(e,ench.getInt(key,1),true);} meta.getPersistentDataContainer().set(idKey,PersistentDataType.STRING,id); item.setItemMeta(meta); return item; }
    public void give(Player p,String id) { ItemStack item=create(id); if(item==null)return; int slot=Math.max(0,Math.min(35,config.getInt("items."+id+".slot",-1))); if(config.getInt("items."+id+".slot",-1)>=0)p.getInventory().setItem(slot,item);else p.getInventory().addItem(item); }
    public boolean matches(ItemStack item,String id) { if(item==null||!item.hasItemMeta())return false; String value=item.getItemMeta().getPersistentDataContainer().get(idKey,PersistentDataType.STRING); return id.equals(value); }
    public void reloadFromDisk() { reload(); }
    private String color(String s){return ChatColor.translateAlternateColorCodes('&',s);}
}
