package com.cppcxy.ide.setting;

import com.intellij.testFramework.HeavyPlatformTestCase;
import com.intellij.testFramework.PlatformTestUtil;
import com.redhat.devtools.lsp4ij.LanguageServerManager;
import com.redhat.devtools.lsp4ij.LanguageServiceAccessor;
import com.redhat.devtools.lsp4ij.ServerStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class StockRuntimeRestartTest extends HeavyPlatformTestCase {
    private static final String SERVER_ID = "EmmyLua";

    public void testStockAnalyzerRestartsOnRuntimeChange() throws Exception {
        Path binary = Path.of(System.getProperty("nativeProbeBinary")).toRealPath();
        var settings = EmmyLuaSettings.getInstance();
        String oldLocation = settings.getLocation();
        String oldVersion = settings.getLuaVersion();
        var manager = LanguageServerManager.getInstance(getProject());
        var runtime = LuaRuntimeConfiguration.get(getProject());
        var stopOptions = new LanguageServerManager.StopOptions().setWillDisable(false);
        try {
            settings.setLocation(binary.toString());
            manager.start(SERVER_ID, new LanguageServerManager.StartOptions().setForceStart(true));
            PlatformTestUtil.waitWithEventsDispatching("initial analyzer startup",
                    () -> manager.getServerStatus(SERVER_ID) == ServerStatus.started, 20);
            ProcessHandle original = startedAnalyzer(binary);

            settings.setLuaVersion("Lua5.2".equals(oldVersion) ? "Lua5.3" : "Lua5.2");
            runtime.refresh();
            PlatformTestUtil.waitWithEventsDispatching("replacement analyzer startup",
                    () -> !original.isAlive() && manager.getServerStatus(SERVER_ID) == ServerStatus.started, 20);
            ProcessHandle replacement = startedAnalyzer(binary);
            assertFalse("Expected a new analyzer process", original.equals(replacement));

            manager.stop(SERVER_ID, stopOptions);
            PlatformTestUtil.waitWithEventsDispatching("replacement analyzer shutdown",
                    () -> !replacement.isAlive() && manager.getServerStatus(SERVER_ID) == ServerStatus.stopped, 20);

            runtime.refresh();
            // Give the debounced settings refresh time to run and reveal an unintended restart.
            for (int i = 0; i < 30; i++) {
                Thread.sleep(30);
                PlatformTestUtil.dispatchAllEventsInIdeEventQueue();
                assertEquals(ServerStatus.stopped, manager.getServerStatus(SERVER_ID));
            }
            Files.writeString(Path.of(System.getProperty("nativeProbeResult")),
                    original.pid() + " -> " + replacement.pid() + " -> stopped\n");
        } finally {
            try {
                manager.stop(SERVER_ID, stopOptions);
            } finally {
                settings.setLocation(oldLocation);
                settings.setLuaVersion(oldVersion);
            }
        }
    }

    private ProcessHandle startedAnalyzer(Path expectedBinary) throws IOException {
        // The same executable can serve multiple projects in this test JVM.
        var servers = LanguageServiceAccessor.getInstance(getProject()).getStartedServers().stream()
                .filter(server -> SERVER_ID.equals(server.getServerDefinition().getId()))
                .filter(server -> server.getServerStatus() == ServerStatus.started)
                .toList();
        assertEquals("Expected one started EmmyLua server for the test project", 1, servers.size());
        Long pid = servers.get(0).getCurrentProcessId();
        assertNotNull("Expected the started server to have a PID", pid);
        ProcessHandle process = ProcessHandle.of(pid).orElseThrow(() -> new AssertionError("Missing analyzer PID " + pid));
        String command = process.info().command().orElseThrow(() -> new AssertionError("Missing command for PID " + pid));
        assertTrue("Unexpected analyzer executable: " + command, Files.isSameFile(expectedBinary, Path.of(command)));
        assertTrue("Expected the analyzer to be running", process.isAlive());
        return process;
    }
}
