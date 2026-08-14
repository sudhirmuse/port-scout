/* Copyright 2026 Sudhir Mishra. SPDX-License-Identifier: Apache-2.0 */
package dev.sudhirmuse.portscout;

import java.io.IOException;
import java.util.List;

public final class PortScoutCli {
    private PortScoutCli() {}

    public static void main(String[] args) {
        int code = run(args);
        if (code != 0) System.exit(code);
    }

    static int run(String[] args) {
        Integer port = null;
        boolean json = false;
        try {
            for (int index = 0; index < args.length; index++) {
                switch (args[index]) {
                    case "--json" -> json = true;
                    case "--port" -> {
                        if (++index >= args.length) throw new IllegalArgumentException("--port requires a value");
                        port = Integer.parseInt(args[index]);
                    }
                    case "--help", "-h" -> { printHelp(); return 0; }
                    default -> throw new IllegalArgumentException("Unknown option: " + args[index]);
                }
            }
            List<Listener> listeners = new PortScout().find(port);
            System.out.print(json ? json(listeners) : text(listeners));
            return 0;
        } catch (IOException | InterruptedException | IllegalArgumentException exception) {
            if (exception instanceof InterruptedException) Thread.currentThread().interrupt();
            System.err.println("Unable to inspect ports: " + exception.getMessage());
            return 2;
        }
    }

    private static String text(List<Listener> listeners) {
        if (listeners.isEmpty()) return "No listening TCP ports found.\n";
        StringBuilder output = new StringBuilder(String.format("%-24s %-6s %-8s %-18s %s%n", "ADDRESS", "PORT", "PID", "PROCESS", "COMMAND"));
        for (Listener item : listeners) {
            output.append(String.format("%-24s %-6d %-8s %-18s %s%n", item.address(), item.port(),
                item.pid() < 0 ? "?" : item.pid(), item.process(), item.command()));
        }
        return output.toString();
    }

    private static String json(List<Listener> listeners) {
        StringBuilder output = new StringBuilder("[\n");
        for (int index = 0; index < listeners.size(); index++) {
            Listener item = listeners.get(index);
            if (index > 0) output.append(",\n");
            output.append("  {\"address\":\"").append(escape(item.address())).append("\",\"port\":").append(item.port())
                .append(",\"pid\":").append(item.pid()).append(",\"process\":\"").append(escape(item.process()))
                .append("\",\"user\":\"").append(escape(item.user())).append("\",\"command\":\"")
                .append(escape(item.command())).append("\"}");
        }
        return output.append("\n]\n").toString();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
            .replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t");
    }

    private static void printHelp() { System.out.println("Usage: port-scout [--port N] [--json]"); }
}
