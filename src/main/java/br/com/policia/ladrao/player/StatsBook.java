package br.com.policia.ladrao.player;

import br.com.policia.ladrao.PoliciaLadraoPlugin;
import br.com.policia.ladrao.game.Match;
import br.com.policia.ladrao.game.GameModels.PlayerState;
import br.com.policia.ladrao.game.GameModels.Team;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.persistence.PersistentDataType;

/** Livro temporário da arena; nunca deve ser entregue fora de uma partida. */
public final class StatsBook {
    private final PoliciaLadraoPlugin plugin;
    private final NamespacedKey key;

    public StatsBook(PoliciaLadraoPlugin plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "arena-stats-book");
    }

    public ItemStack create(Match match, Player viewer) {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta) book.getItemMeta();
        if (meta == null) return book;

        meta.setTitle("Estatísticas");
        meta.setAuthor("Polícia & Ladrão");
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        meta.addPage(pageOne(match, viewer), pageTwo(match));
        book.setItemMeta(meta);
        return book;
    }

    public boolean isStatsBook(ItemStack item) {
        if (item == null || item.getType() != Material.WRITTEN_BOOK || !item.hasItemMeta()) return false;
        Byte value = item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        return value != null && value == (byte) 1;
    }

    public void give(Player player, Match match) {
        player.getInventory().addItem(create(match, player));
    }

    public void open(Player player, Match match) {
        player.openBook(create(match, player));
    }

    private String pageOne(Match match, Player viewer) {
        Team team = match.team(viewer.getUniqueId());
        PlayerState state = match.playerState(viewer.getUniqueId());
        return color("&0&lESTATÍSTICAS\n\n")
                + color("&8Arena: &0" + match.arena().name() + "\n")
                + color("&8Estado: &0" + match.state() + "\n")
                + color("&8Tempo: &0" + format(match.seconds()) + "\n\n")
                + color("&8Sua equipe: &0" + (team == null ? "Espectador" : team.label()) + "\n")
                + color("&8Sua situação: &0" + (state == null ? "-" : state) + "\n\n")
                + color("&2Ladrões: &0" + match.countTeam(Team.THIEF) + "\n")
                + color("&1Policiais: &0" + match.countTeam(Team.POLICE));
    }

    private String pageTwo(Match match) {
        return color("&0&lOBJETIVOS E FUGA\n\n")
                + color("&8Presos: &0" + match.countState(PlayerState.CAPTURED) + "\n")
                + color("&8Fugitivos: &0" + match.fugitives() + "\n")
                + color("&8Objetivos: &0" + match.completedObjectives().size()
                        + " / " + match.arena().objectives().size() + "\n\n")
                + color("&8A fuga é livre. Procure passagens, alavancas, portas e rotas alternativas do mapa.");
    }

    private String format(int seconds) {
        return String.format("%02d:%02d", Math.max(0, seconds) / 60, Math.max(0, seconds) % 60);
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
