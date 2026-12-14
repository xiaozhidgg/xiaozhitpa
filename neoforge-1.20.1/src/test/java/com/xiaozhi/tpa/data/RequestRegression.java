package com.xiaozhi.tpa.data;

import java.util.UUID;
import static com.xiaozhi.tpa.data.TpaManager.*;

/** Standalone regression tests with a deterministic clock; no game server needed. */
public final class RequestRegression {
    public static void main(String[] args) {
        UUID a = new UUID(0, 1), b = new UUID(0, 2), c = new UUID(0, 3);
        clear();
        send(a, b, 0);
        send(b, c, 1);
        check(incoming(b, 2).from().equals(a), "sending must not cancel a received request");
        check(outgoing(b, 2).target().equals(c), "independent outgoing request");
        removeIncoming(b);
        check(outgoing(a, 3) == null && incoming(b, 3) == null, "remove both indexes");
        check(incoming(c, 3).from().equals(b), "keep unrelated request");
        check(outgoing(b, 60001) != null, "preserve original 60s boundary");
        check(incoming(c, 60002) == null && outgoing(b, 60002) == null, "expire both indexes");
        send(a, b, 70000);
        check(outgoing(a, 130001) == null, "expire on sender lookup");
        send(a, c, 130002);
        removeIncoming(b);
        check(outgoing(a, 130003).target().equals(c), "old recipient cannot cancel new request");
        send(c, a, 130004);
        check(incoming(c, 130005) != null && incoming(a, 130005) != null, "mutual requests");
        clear();
        check(outgoing(a, 130006) == null && incoming(a, 130006) == null, "server stop");
        System.out.println("PASS: request lifecycle");
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
