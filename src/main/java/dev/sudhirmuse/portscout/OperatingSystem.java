/* Copyright 2026 Sudhir Mishra. SPDX-License-Identifier: Apache-2.0 */
package dev.sudhirmuse.portscout;

enum OperatingSystem {
    WINDOWS, LINUX, MAC;

    static OperatingSystem current() {
        String name = System.getProperty("os.name", "").toLowerCase();
        if (name.contains("win")) return WINDOWS;
        if (name.contains("mac")) return MAC;
        if (name.contains("linux")) return LINUX;
        throw new IllegalStateException("Unsupported operating system: " + name);
    }
}
