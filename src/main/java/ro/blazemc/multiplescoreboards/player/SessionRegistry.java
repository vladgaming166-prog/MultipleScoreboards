package ro.blazemc.multiplescoreboards.player;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionRegistry {

    private final ConcurrentHashMap<UUID, PlayerSession> sessions = new ConcurrentHashMap<>();

    public PlayerSession get(Player player) {
        return player == null ? null : sessions.get(player.getUniqueId());
    }

    public PlayerSession get(UUID id) {
        return id == null ? null : sessions.get(id);
    }

    public void put(PlayerSession session) {
        sessions.put(session.playerId(), session);
    }

    public PlayerSession remove(Player player) {
        return player == null ? null : sessions.remove(player.getUniqueId());
    }

    public PlayerSession remove(UUID id) {
        return sessions.remove(id);
    }

    public Collection<PlayerSession> all() {
        return sessions.values();
    }

    public int size() {
        return sessions.size();
    }

    public void clear() {
        sessions.clear();
    }
}
