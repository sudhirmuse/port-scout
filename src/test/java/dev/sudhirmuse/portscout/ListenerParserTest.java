/* Copyright 2026 Sudhir Mishra. SPDX-License-Identifier: Apache-2.0 */
package dev.sudhirmuse.portscout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListenerParserTest {
    private final ListenerParser parser = new ListenerParser();

    @Test
    void parsesWindowsNetstatIpv4AndIpv6() {
        String output = """
              TCP    0.0.0.0:8080         0.0.0.0:0       LISTENING       4242
              TCP    [::]:5432            [::]:0          LISTENING       99
              TCP    127.0.0.1:5000       127.0.0.1:1234  ESTABLISHED     10
            """;
        var result = parser.parseWindows(output);
        assertEquals(2, result.size());
        assertEquals(new NativeListener("0.0.0.0", 8080, 4242, ""), result.getFirst());
        assertEquals(5432, result.get(1).port());
    }

    @Test
    void parsesLinuxSsWithAndWithoutProcessDetails() {
        String output = """
            State  Recv-Q Send-Q Local Address:Port Peer Address:Port Process
            LISTEN 0      100    127.0.0.1:8080     0.0.0.0:* users:((\"java\",pid=4242,fd=10))
            LISTEN 0      128    [::]:5432          [::]:*
            """;
        var result = parser.parseLinux(output);
        assertEquals(2, result.size());
        assertEquals(new NativeListener("127.0.0.1", 8080, 4242, "java"), result.getFirst());
        assertEquals(-1, result.get(1).pid());
    }

    @Test
    void parsesMacLsof() {
        String output = """
            COMMAND PID USER FD TYPE DEVICE SIZE/OFF NODE NAME
            java 4242 sudhir 10u IPv6 0x1 0t0 TCP *:8080 (LISTEN)
            """;
        var result = parser.parseMac(output);
        assertEquals(1, result.size());
        assertEquals(new NativeListener("*", 8080, 4242, "java"), result.getFirst());
    }
}
