package com.gel.cleaner;

import java.io.File;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import static org.junit.Assert.*;

/** Real benign subprocess tests. Never invoke su, getprop or host shell commands. */
public final class AndroidCommandTest {
    public static final class Child {
        public static void main(String[] args) throws Exception {
            switch (args[0]) {
                case "ok":
                    System.out.print("  1234\nsecond");
                    System.err.print("not stdout");
                    break;
                case "fail":
                    System.out.print("not valid");
                    System.exit(2);
                    break;
                case "sleep":
                    Thread.sleep(30_000);
                    break;
                case "flood":
                    for (int i = 0; i < 8192; i++) System.out.print("x");
                    break;
                default: throw new AssertionError(args[0]);
            }
        }
    }

    private static String[] child(String mode) throws Exception {
        File java = new File(System.getProperty("java.home"), "bin/java");
        File classpath = new File(Child.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI());
        return new String[]{java.getAbsolutePath(), "-cp", classpath.getAbsolutePath(),
                Child.class.getName(), mode};
    }

    @Test public void actualOutputAndExitStatus() throws Exception {
        AndroidCommand.Result good = AndroidCommand.runBounded(5000, child("ok"));
        assertTrue(good.success());
        assertEquals("1234", good.firstLine());
        assertFalse(good.output.contains("not stdout"));
        AndroidCommand.Result failed = AndroidCommand.runBounded(5000, child("fail"));
        assertTrue(failed.completed);
        assertEquals(2, failed.exitCode);
        assertEquals("", failed.firstLine());
    }

    @Test public void sleepingProcessTimesOutInsteadOfWaitingForReadLine() throws Exception {
        long start = System.nanoTime();
        AndroidCommand.Result result = AndroidCommand.runBounded(300, child("sleep"));
        assertFalse(result.completed);
        assertEquals("", result.firstLine());
        assertTrue("30-second sleeper must return within bounded test time",
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) < 5000);
    }

    @Test public void oversizedOutputFailsClosed() throws Exception {
        assertFalse(AndroidCommand.runBounded(5000, child("flood")).success());
    }

    @Test public void androidCommandCannotRunOnHostJvm() throws Exception {
        assertFalse(AndroidCommand.isAndroidRuntime());
        assertFalse(AndroidCommand.runAndroid(5000, child("ok")).completed);
    }

    @Test public void rootPathCannotInjectOrEscapeSysfs() {
        assertEquals("cat '/sys/class/power_supply/battery/current_now'",
                AndroidCommand.rootReadCommand("/sys/class/power_supply/battery/current_now"));
        for (String invalid : new String[]{null, "/sys", "/proc/self/status",
                "/sys/../etc/passwd", "/sys/a;id", "/sys/a'foo", "/sys/a\nfoo",
                "/sys/$HOME", "/sys/a b", "/sys/a//b", "/sys/a/./b", "/sys/a/"}) {
            assertNull(invalid, AndroidCommand.rootReadCommand(invalid));
        }
    }
}
