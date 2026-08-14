/* Copyright 2026 Sudhir Mishra. SPDX-License-Identifier: Apache-2.0 */
package dev.sudhirmuse.portscout;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

interface CommandRunner {
    String run(List<String> command) throws IOException, InterruptedException;

    static CommandRunner system() {
        return command -> {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int code = process.waitFor();
            if (code != 0) throw new IOException(command.getFirst() + " exited with status " + code + ": " + output.strip());
            return output;
        };
    }
}
