package com.tang.intellij.lua.debugger;

import com.intellij.openapi.extensions.ExtensionPointName;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

/**
 * Lets integrations with their own debugger suppress new EmmyLua line breakpoints in a file.
 * Existing breakpoints remain unchanged. Any filter can veto placement, regardless of order.
 */
@FunctionalInterface
public interface LuaLineBreakpointFilter {
    /** The plugin ID qualifies the lineBreakpointFilter extension declared in plugin.xml. */
    ExtensionPointName<LuaLineBreakpointFilter> EP_NAME =
            ExtensionPointName.create("com.cppcxy.Intellij-EmmyLua.lineBreakpointFilter");

    /**
     * Checks whether this integration handles line breakpoints in the file.
     * The check must be fast, thread-safe and free of I/O on UI and background threads, including during indexing.
     * The platform logs filter failures and continues with the other filters, but propagates cancellation.
     *
     * @return true to suppress EmmyLua line breakpoints in this file, or false to abstain
     */
    boolean suppressesLineBreakpoints(@NotNull Project project, @NotNull VirtualFile file);
}
