/* Copyright 2026 Sudhir Mishra. SPDX-License-Identifier: Apache-2.0 */
package dev.sudhirmuse.portscout;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ListenerParser {
    private static final Pattern WINDOWS = Pattern.compile("^\\s*TCP\\s+(\\S+):(\\d+)\\s+\\S+\\s+LISTENING\\s+(\\d+)\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern LINUX_PID = Pattern.compile("pid=(\\d+)");
    private static final Pattern LINUX_PROCESS = Pattern.compile("\"([^\"]+)\"");

    List<NativeListener> parseWindows(String output) {
        List<NativeListener> listeners = new ArrayList<>();
        output.lines().forEach(line -> {
            Matcher matcher = WINDOWS.matcher(line);
            if (matcher.matches()) {
                listeners.add(new NativeListener(matcher.group(1), Integer.parseInt(matcher.group(2)),
                    Long.parseLong(matcher.group(3)), ""));
            }
        });
        return listeners;
    }

    List<NativeListener> parseLinux(String output) {
        List<NativeListener> listeners = new ArrayList<>();
        output.lines().filter(line -> !line.strip().startsWith("State ")).forEach(line -> {
            String[] columns = line.strip().split("\\s+", 6);
            if (columns.length < 5 || !columns[0].equalsIgnoreCase("LISTEN")) return;
            Endpoint endpoint = endpoint(columns[3]);
            String processColumn = columns.length == 6 ? columns[5] : "";
            Matcher pidMatcher = LINUX_PID.matcher(processColumn);
            Matcher processMatcher = LINUX_PROCESS.matcher(processColumn);
            long pid = pidMatcher.find() ? Long.parseLong(pidMatcher.group(1)) : -1;
            String process = processMatcher.find() ? processMatcher.group(1) : "";
            listeners.add(new NativeListener(endpoint.address(), endpoint.port(), pid, process));
        });
        return listeners;
    }

    List<NativeListener> parseMac(String output) {
        List<NativeListener> listeners = new ArrayList<>();
        output.lines().filter(line -> !line.startsWith("COMMAND ")).forEach(line -> {
            String[] columns = line.strip().split("\\s+");
            if (columns.length < 9) return;
            String endpointText = columns[8];
            Endpoint endpoint = endpoint(endpointText.substring(endpointText.lastIndexOf('>') + 1));
            listeners.add(new NativeListener(endpoint.address(), endpoint.port(), Long.parseLong(columns[1]), columns[0]));
        });
        return listeners;
    }

    private Endpoint endpoint(String value) {
        int separator = value.lastIndexOf(':');
        if (separator < 0) throw new IllegalArgumentException("Unrecognized endpoint: " + value);
        String address = value.substring(0, separator);
        if (address.startsWith("[") && address.endsWith("]")) address = address.substring(1, address.length() - 1);
        if (address.isBlank()) address = "*";
        return new Endpoint(address, Integer.parseInt(value.substring(separator + 1)));
    }

    private record Endpoint(String address, int port) {}
}
