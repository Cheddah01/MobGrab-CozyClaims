package com.mobgrab.diagnostics;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.LongSupplier;
import java.util.logging.Logger;

/** Admin-enabled pickup outcomes, limited to ten records in sixty seconds. */
public final class PickupDiagnostics {
    private final Logger log;
    private final LongSupplier clock;
    private final Map<UUID, Session> sessions = new HashMap<>();

    public PickupDiagnostics(Logger log) { this(log, System::currentTimeMillis); }

    PickupDiagnostics(Logger log, LongSupplier clock) {
        this.log = log;
        this.clock = clock;
    }

    public void start(UUID player) {
        sessions.entrySet().removeIf(entry -> entry.getValue().expires <= clock.getAsLong());
        sessions.put(player, new Session(clock.getAsLong() + 60_000));
    }

    public void record(UUID player, String outcome) {
        Session session = sessions.get(player);
        if (session == null) return;
        if (clock.getAsLong() >= session.expires || session.remaining <= 0) {
            sessions.remove(player);
            return;
        }
        session.remaining--;
        log.info("[pickup-debug] " + outcome);
    }

    public void remove(UUID player) { sessions.remove(player); }
    public void clear() { sessions.clear(); }

    private static final class Session {
        private final long expires;
        private int remaining = 10;
        private Session(long expires) { this.expires = expires; }
    }
}
