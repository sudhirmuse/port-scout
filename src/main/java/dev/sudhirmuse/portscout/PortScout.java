/* Copyright 2026 Sudhir Mishra. SPDX-License-Identifier: Apache-2.0 */
package dev.sudhirmuse.portscout;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

public final class PortScout {
    private final CommandRunner runner;
    private final OperatingSystem operatingSystem;
    private final ListenerParser parser = new ListenerParser();

    public PortScout() {
        this(CommandRunner.system(), OperatingSystem.current());
    }

    PortScout(CommandRunner runner, OperatingSystem operatingSystem) {
        this.runner = runner;
        this.operatingSystem = operatingSystem;
    }

    public List<Listener> find(Integer requestedPort) throws IOException, InterruptedException {
        if (requestedPort != null && (requestedPort < 1 || requestedPort > 65535)) {
            throw new IllegalArgumentException("port must be between 1 and 65535");
        }
        List<NativeListener> nativeListeners = switch (operatingSystem) {
            case WINDOWS -> parser.parseWindows(runner.run(List.of("netstat", "-ano", "-p", "tcp")));
            case LINUX -> parser.parseLinux(runner.run(List.of("ss", "-ltnp")));
            case MAC -> parser.parseMac(runner.run(List.of("lsof", "-nP", "-iTCP", "-sTCP:LISTEN")));
        };
        return nativeListeners.stream()
            .filter(listener -> requestedPort == null || listener.port() == requestedPort)
            .map(this::enrich)
            .distinct()
            .sorted(Comparator.comparingInt(Listener::port).thenComparing(Listener::address))
            .toList();
    }

    private Listener enrich(NativeListener listener) {
        if (listener.pid() < 0) return new Listener(listener.address(), listener.port(), -1, listener.process(), "", "");
        return ProcessHandle.of(listener.pid()).map(handle -> {
            ProcessHandle.Info info = handle.info();
            String command = info.commandLine().orElseGet(() -> info.command().orElse(""));
            String process = listener.process().isBlank()
                ? info.command().map(path -> path.substring(Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\')) + 1)).orElse("")
                : listener.process();
            return new Listener(listener.address(), listener.port(), listener.pid(), process,
                info.user().orElse(""), command);
        }).orElse(new Listener(listener.address(), listener.port(), listener.pid(), listener.process(), "", ""));
    }
}
