package com.gel.cleaner;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Android-only command boundary. Small outputs; never wait on a pipe for a line. */
final class AndroidCommand {
    private static final int MAX_OUTPUT = 4096;

    private AndroidCommand() {}

    static boolean isAndroidRuntime() {
        return "Dalvik".equals(System.getProperty("java.vm.name"))
                && "Android Runtime".equals(System.getProperty("java.runtime.name"));
    }

    static boolean isSafeSysPath(String path) {
        if (path == null || !path.startsWith("/sys/")
                || !path.matches("/sys/[A-Za-z0-9_./-]+")) return false;
        for (String segment : path.substring(1).split("/", -1)) {
            if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)) return false;
        }
        return true;
    }

    static String rootReadCommand(String path) {
        // su -c expects a shell command string. Restrict its only argument to
        // literal sysfs paths; no metacharacters, options or traversal.
        return isSafeSysPath(path) ? "cat '" + path + "'" : null;
    }

    static final class Result {
        final boolean completed;
        final int exitCode;
        final String output;

        Result(boolean completed, int exitCode, String output) {
            this.completed = completed;
            this.exitCode = exitCode;
            this.output = output;
        }

        boolean success() { return completed && exitCode == 0; }

        String firstLine() {
            if (!success()) return "";
            int newline = output.indexOf('\n');
            return (newline < 0 ? output : output.substring(0, newline)).trim();
        }
    }

    private static Result incomplete() {
        return new Result(false, -1, "");
    }

    /** Never launch Android tools on a host JVM (including Robolectric). */
    static Result runAndroid(long timeoutMillis, String... command) {
        return isAndroidRuntime() ? runBounded(timeoutMillis, command) : incomplete();
    }

    /** Generic bounded process primitive; package-private for harmless JVM tests. */
    static Result runBounded(long timeoutMillis, String... command) {
        if (timeoutMillis <= 0 || command == null || command.length == 0) return incomplete();
        Process process = null;
        final long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis);
        try {
            process = new ProcessBuilder(command).start();
            process.getOutputStream().close();
            InputStream stdout = process.getInputStream();
            InputStream stderr = process.getErrorStream();
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[512];

            // Poll available bytes, not readLine()/EOF: even after the child exits
            // another process can keep the inherited stdout/stderr pipe open.
            for (;;) {
                if (!drainAvailable(stdout, output, buffer)) return incomplete();
                if (!drainAvailable(stderr, null, buffer)) return incomplete();
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0L) return incomplete();
                if (process.waitFor(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(20)),
                        TimeUnit.NANOSECONDS)) {
                    if (!drainAvailable(stdout, output, buffer)) return incomplete();
                    return new Result(true, process.exitValue(),
                            new String(output.toByteArray(), StandardCharsets.UTF_8));
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return incomplete();
        } catch (IOException | RuntimeException unavailable) {
            return incomplete();
        } finally {
            if (process != null) {
                try { if (process.isAlive()) process.destroyForcibly(); }
                catch (RuntimeException ignored) {}
                try { process.getInputStream().close(); } catch (IOException ignored) {}
                try { process.getErrorStream().close(); } catch (IOException ignored) {}
                try { process.getOutputStream().close(); } catch (IOException ignored) {}
            }
        }
    }

    private static boolean drainAvailable(InputStream input, ByteArrayOutputStream output,
                                          byte[] buffer) throws IOException {
        // Bound each pass even if a writer continually replenishes the pipe.
        int budget = MAX_OUTPUT;
        int available;
        while (budget > 0 && (available = input.available()) > 0) {
            int read = input.read(buffer, 0, Math.min(Math.min(available, budget), buffer.length));
            if (read <= 0) break;
            budget -= read;
            if (output != null) {
                if (read > MAX_OUTPUT - output.size()) return false;
                output.write(buffer, 0, read);
            }
        }
        return output == null || output.size() < MAX_OUTPUT || input.available() == 0;
    }
}
