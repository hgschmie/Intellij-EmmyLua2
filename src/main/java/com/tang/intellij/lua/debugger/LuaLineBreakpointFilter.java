package com.tang.intellij.lua.debugger;

import com.intellij.openapi.extensions.ExtensionPointName;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

/** Lets integrations with their own debugger suppress EmmyLua line breakpoint placement for a file. */
@FunctionalInterface
public interface LuaLineBreakpointFilter {
    ExtensionPointName<LuaLineBreakpointFilter> EP_NAME =
            ExtensionPointName.create("com.cppcxy.Intellij-EmmyLua.lineBreakpointFilter");

    /**
     * Checks whether this integration handles line breakpoints in the file.
     * Implementations run during editor updates and must avoid I/O and starting a debugger.
     *
     * @return true to suppress EmmyLua placement, or false to leave the decision to the other filters
     */
    boolean suppressesBreakpoint(@NotNull Project project, @NotNull VirtualFile file);
}
