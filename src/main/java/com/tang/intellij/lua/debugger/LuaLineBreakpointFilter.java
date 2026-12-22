package com.tang.intellij.lua.debugger;

import com.intellij.openapi.extensions.ExtensionPointName;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

/**
 * Lets integrations with their own debugger suppress new EmmyLua line breakpoints in a file.
 * Existing breakpoints remain unchanged. Any filter can veto placement, regardless of order.
 * <pre>{@code
 * <extensions defaultExtensionNs="com.cppcxy.Intellij-EmmyLua">
 *     <lineBreakpointFilter implementation="com.example.HostBreakpointFilter"/>
 * </extensions>
 * }</pre>
 */
@FunctionalInterface
public interface LuaLineBreakpointFilter {
    /** The plugin ID qualifies the lineBreakpointFilter extension declared in plugin.xml. */
    ExtensionPointName<LuaLineBreakpointFilter> EP_NAME =
            ExtensionPointName.create("com.cppcxy.Intellij-EmmyLua.lineBreakpointFilter");

    /**
     * Checks a file repeatedly during editor updates, on any thread and during indexing.
     * Implementations must be fast and thread-safe and must avoid I/O and index lookups.
     * The platform logs filter failures and continues with the other filters, but propagates cancellation.
     *
     * @return true to suppress EmmyLua line breakpoints in this file, or false to abstain
     */
    boolean suppressesLineBreakpoints(@NotNull Project project, @NotNull VirtualFile file);
}
