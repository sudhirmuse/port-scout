/* Copyright 2026 Sudhir Mishra. SPDX-License-Identifier: Apache-2.0 */
package dev.sudhirmuse.portscout;

public record Listener(String address, int port, long pid, String process, String user, String command) {}
