package com.mobgrab.diagnostics;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class PickupDiagnosticsTest {
    @Test void onlyOptedInPlayerIsLoggedWithinTimeAndCountLimits() {
        var logs = new ArrayList<String>();
        var logger = Logger.getAnonymousLogger();
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            public void publish(LogRecord record) { logs.add(record.getMessage()); }
            public void flush() {}
            public void close() {}
        });
        var now = new AtomicLong();
        var trace = new PickupDiagnostics(logger, now::get);
        var owner = UUID.randomUUID();
        trace.record(owner, "not enabled");
        trace.start(owner);
        trace.record(UUID.randomUUID(), "other player");
        assertTrue(logs.isEmpty());
        trace.record(owner, "REGION_DENIED WorldGuard");
        assertEquals(List.of("[pickup-debug] REGION_DENIED WorldGuard"), logs);
        for (int i = 0; i < 20; i++) trace.record(owner, "more");
        assertEquals(10, logs.size());
        trace.start(owner);
        now.set(60_000);
        trace.record(owner, "expired");
        assertEquals(10, logs.size());
        trace.start(owner);
        trace.remove(owner);
        trace.record(owner, "quit");
        trace.start(owner);
        trace.clear();
        trace.record(owner, "disabled");
        assertEquals(10, logs.size());
    }
}
