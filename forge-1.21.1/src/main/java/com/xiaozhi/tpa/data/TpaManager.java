package com.xiaozhi.tpa.data;

import com.xiaozhi.tpa.util.Reference;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * In-memory store of pending teleport requests.
 * A player can have at most one outgoing and one incoming request at a time
 * (mirroring the reference implementation). Requests expire after {@link Reference#TPA_TIMEOUT}.
 *
 * <p>Note: this data is intentionally <em>not</em> persisted; it is per-session state only.</p>
 */
public final class TpaManager {
    private static final Map<UUID, TpaRequest> INCOMING = new HashMap<>(); // target -> request
    private static final Map<UUID, TpaRequest> OUTGOING = new HashMap<>(); // sender -> request

    private TpaManager() {}

    public static boolean hasIncoming(ServerPlayer target) {
        return getIncoming(target) != null;
    }

    public static boolean hasOutgoing(ServerPlayer from) {
        return outgoing(from.getUUID(), System.currentTimeMillis()) != null;
    }

    public static TpaRequest getIncoming(ServerPlayer target) {
        return incoming(target.getUUID(), System.currentTimeMillis());
    }

    public static void sendRequest(ServerPlayer from, ServerPlayer to) {
        send(from.getUUID(), to.getUUID(), System.currentTimeMillis());
    }

    public static void removeRequest(ServerPlayer target) {
        removeIncoming(target.getUUID());
    }

    // The caller checks availability on the server thread. Keep the other direction intact.
    static void send(UUID from, UUID target, long now) {
        unlink(OUTGOING.get(from));
        removeIncoming(target);
        TpaRequest request = new TpaRequest(from, target, now);
        INCOMING.put(target, request);
        OUTGOING.put(from, request);
    }

    static TpaRequest incoming(UUID target, long now) {
        return active(INCOMING.get(target), now);
    }

    static TpaRequest outgoing(UUID from, long now) {
        return active(OUTGOING.get(from), now);
    }

    static void removeIncoming(UUID target) {
        unlink(INCOMING.get(target));
    }

    private static TpaRequest active(TpaRequest request, long now) {
        if (request != null && now - request.timestamp() > Reference.TPA_TIMEOUT) {
            unlink(request);
            return null;
        }
        return request;
    }

    private static void unlink(TpaRequest request) {
        if (request == null) return;
        INCOMING.remove(request.target(), request);
        OUTGOING.remove(request.from(), request);
    }

    public static void clear() {
        INCOMING.clear();
        OUTGOING.clear();
    }
}
