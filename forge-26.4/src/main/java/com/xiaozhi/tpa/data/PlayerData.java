package com.xiaozhi.tpa.data;

import com.xiaozhi.tpa.util.HomePos;
import com.xiaozhi.tpa.util.Reference;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * World-level persistent data for all players: named homes (grouped by dimension),
 * the last "back" position per player, and the auto-accept flag per player.
 *
 * <p>Stored in the overworld's {@code SavedData} registry under the key
 * {@link Reference#PLAYER_DATA_NAME}, so it survives restarts.</p>
 */
public class PlayerData extends SavedData {
    private final Map<UUID, Map<Identifier, Map<String, HomePos>>> homes = new HashMap<>();
    private final Map<UUID, HomePos> backs = new HashMap<>();
    private final Map<UUID, Boolean> autoAccept = new HashMap<>();

    public PlayerData() {
        super();
    }

    private static final SavedDataType<PlayerData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(Reference.MODID, Reference.PLAYER_DATA_NAME),
            PlayerData::new, CompoundTag.CODEC.xmap(PlayerData::load, PlayerData::save), DataFixTypes.LEVEL);

    public static PlayerData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public static PlayerData load(CompoundTag tag) {
        PlayerData data = new PlayerData();

        CompoundTag homesTag = tag.getCompoundOrEmpty("homes");
        for (String uuidStr : homesTag.keySet()) {
            UUID uuid = UUID.fromString(uuidStr);
            CompoundTag dimsTag = homesTag.getCompoundOrEmpty(uuidStr);
            Map<Identifier, Map<String, HomePos>> dims = new HashMap<>();
            for (String dimStr : dimsTag.keySet()) {
                Identifier dim = Identifier.tryParse(dimStr);
                if (dim == null) {
                    continue;
                }
                CompoundTag namesTag = dimsTag.getCompoundOrEmpty(dimStr);
                Map<String, HomePos> names = new HashMap<>();
                for (String name : namesTag.keySet()) {
                    names.put(name, HomePos.fromNBT(namesTag.getCompoundOrEmpty(name)));
                }
                dims.put(dim, names);
            }
            data.homes.put(uuid, dims);
        }

        CompoundTag backsTag = tag.getCompoundOrEmpty("backs");
        for (String uuidStr : backsTag.keySet()) {
            UUID uuid = UUID.fromString(uuidStr);
            data.backs.put(uuid, HomePos.fromNBT(backsTag.getCompoundOrEmpty(uuidStr)));
        }

        CompoundTag autoTag = tag.getCompoundOrEmpty("auto_accept_tpa");
        for (String uuidStr : autoTag.keySet()) {
            UUID uuid = UUID.fromString(uuidStr);
            data.autoAccept.put(uuid, autoTag.getBooleanOr(uuidStr, false));
        }

        return data;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        CompoundTag homesTag = new CompoundTag();
        for (Map.Entry<UUID, Map<Identifier, Map<String, HomePos>>> e : homes.entrySet()) {
            CompoundTag dimsTag = new CompoundTag();
            for (Map.Entry<Identifier, Map<String, HomePos>> de : e.getValue().entrySet()) {
                CompoundTag namesTag = new CompoundTag();
                for (Map.Entry<String, HomePos> ne : de.getValue().entrySet()) {
                    namesTag.put(ne.getKey(), ne.getValue().toNBT());
                }
                dimsTag.put(de.getKey().toString(), namesTag);
            }
            homesTag.put(e.getKey().toString(), dimsTag);
        }
        tag.put("homes", homesTag);

        CompoundTag backsTag = new CompoundTag();
        for (Map.Entry<UUID, HomePos> e : backs.entrySet()) {
            backsTag.put(e.getKey().toString(), e.getValue().toNBT());
        }
        tag.put("backs", backsTag);

        CompoundTag autoTag = new CompoundTag();
        for (Map.Entry<UUID, Boolean> e : autoAccept.entrySet()) {
            autoTag.putBoolean(e.getKey().toString(), e.getValue());
        }
        tag.put("auto_accept_tpa", autoTag);

        return tag;
    }

    // ---- homes ----

    public void setHome(UUID uuid, Identifier dim, String name, HomePos pos) {
        homes.computeIfAbsent(uuid, k -> new HashMap<>())
                .computeIfAbsent(dim, k -> new HashMap<>())
                .put(name, pos);
        setDirty();
    }

    public HomePos getHome(UUID uuid, Identifier dim, String name) {
        Map<Identifier, Map<String, HomePos>> dims = homes.get(uuid);
        if (dims == null) {
            return null;
        }
        Map<String, HomePos> names = dims.get(dim);
        if (names == null) {
            return null;
        }
        return names.get(name);
    }

    /** Look up a home by name across ALL dimensions (so /home works cross-dimension). */
    public HomePos getHomeAnywhere(UUID uuid, String name) {
        Map<Identifier, Map<String, HomePos>> dims = homes.get(uuid);
        if (dims == null) {
            return null;
        }
        for (Map<String, HomePos> names_ : dims.values()) {
            HomePos pos = names_.get(name);
            if (pos != null) {
                return pos;
            }
        }
        return null;
    }

    /** All home names across every dimension (for /home suggestions and /listhome). */
    public Collection<String> getAllHomeNames(UUID uuid) {
        Map<Identifier, Map<String, HomePos>> dims = homes.get(uuid);
        if (dims == null) {
            return Collections.emptyList();
        }
        Set<String> names = new HashSet<>();
        for (Map<String, HomePos> list : dims.values()) {
            names.addAll(list.keySet());
        }
        return names;
    }

    /** All homes grouped by dimension (for /listhome). */
    public Map<Identifier, Map<String, HomePos>> getAllHomes(UUID uuid) {
        Map<Identifier, Map<String, HomePos>> dims = homes.get(uuid);
        if (dims == null) {
            return Collections.emptyMap();
        }
        return dims;
    }

    /** Remove a named home from every dimension; returns true if it existed anywhere. */
    public boolean removeHomeAnywhere(UUID uuid, String name) {
        Map<Identifier, Map<String, HomePos>> dims = homes.get(uuid);
        if (dims == null) {
            return false;
        }
        boolean removed = false;
        java.util.Iterator<Map.Entry<Identifier, Map<String, HomePos>>> it = dims.entrySet().iterator();
        while (it.hasNext()) {
            Map<String, HomePos> names_ = it.next().getValue();
            if (names_.remove(name) != null) {
                removed = true;
                if (names_.isEmpty()) {
                    it.remove();
                }
            }
        }
        if (removed) {
            setDirty();
        }
        return removed;
    }

    public void removeHome(UUID uuid, Identifier dim, String name) {
        Map<Identifier, Map<String, HomePos>> dims = homes.get(uuid);
        if (dims == null) {
            return;
        }
        Map<String, HomePos> names = dims.get(dim);
        if (names == null) {
            return;
        }
        names.remove(name);
        if (names.isEmpty()) {
            dims.remove(dim);
        }
        if (dims.isEmpty()) {
            homes.remove(uuid);
        }
        setDirty();
    }

    public Collection<String> getHomeNames(UUID uuid, Identifier dim) {
        Map<Identifier, Map<String, HomePos>> dims = homes.get(uuid);
        if (dims == null) {
            return Collections.emptyList();
        }
        Map<String, HomePos> names = dims.get(dim);
        if (names == null) {
            return Collections.emptyList();
        }
        return names.keySet();
    }

    public Map<String, HomePos> getHomes(UUID uuid, Identifier dim) {
        Map<Identifier, Map<String, HomePos>> dims = homes.get(uuid);
        if (dims == null) {
            return Collections.emptyMap();
        }
        return dims.getOrDefault(dim, Collections.emptyMap());
    }

    // ---- back ----

    public void setBackPosition(UUID uuid, HomePos pos) {
        backs.put(uuid, pos);
        setDirty();
    }

    public HomePos getBackPosition(UUID uuid) {
        return backs.get(uuid);
    }

    // ---- auto-accept TPA ----

    public boolean isAutoAcceptTpa(UUID uuid) {
        return autoAccept.getOrDefault(uuid, false);
    }

    public void setAutoAcceptTpa(UUID uuid, boolean value) {
        autoAccept.put(uuid, value);
        setDirty();
    }
}
