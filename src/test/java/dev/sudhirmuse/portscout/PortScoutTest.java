/* Copyright 2026 Sudhir Mishra. SPDX-License-Identifier: Apache-2.0 */
package dev.sudhirmuse.portscout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PortScoutTest {
    @Test
    void filtersByRequestedPortAndSorts() throws Exception {
        CommandRunner runner = command -> """
            TCP 0.0.0.0:9000 0.0.0.0:0 LISTENING 999999
            TCP 127.0.0.1:8080 0.0.0.0:0 LISTENING 999998
            """;
        var result = new PortScout(runner, OperatingSystem.WINDOWS).find(8080);
        assertEquals(1, result.size());
        assertEquals(8080, result.getFirst().port());
    }

    @Test
    void rejectsInvalidPort() {
        assertThrows(IllegalArgumentException.class,
            () -> new PortScout(command -> "", OperatingSystem.WINDOWS).find(70000));
    }
}
