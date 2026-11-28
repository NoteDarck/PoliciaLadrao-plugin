package br.com.policia.ladrao.game;

import org.bukkit.Location;
import org.bukkit.block.BlockState;
import java.util.LinkedHashMap;
import java.util.Map;

/** Guarda somente o primeiro estado de cada bloco alterado, permitindo rollback idempotente. */
public final class WorldRollback {
    private final Map<Location, BlockState> originals = new LinkedHashMap<>();
    public void record(BlockState state) { if(state != null) originals.putIfAbsent(state.getLocation().clone(), state); }
    public int size() { return originals.size(); }
    public void restore() { originals.values().forEach(state -> state.update(true, false)); originals.clear(); }
}
