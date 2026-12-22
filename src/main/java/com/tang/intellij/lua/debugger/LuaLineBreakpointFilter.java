package com.tang.intellij.lua.debugger;

import com.intellij.openapi.extensions.ExtensionPointName;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

/** Lets integrations with their own debugger suppress EmmyLua line breakpoint placement for a file. */
@FunctionalInterface
public interface LuaLineBreakpointFilter {
    /** The plugin ID qualifies the lineBreakpointFilter extension declared in plugin.xml. */
    ExtensionPointName<LuaLineBreakpointFilter> EP_NAME =
            ExtensionPointName.create("com.cppcxy.Intellij-EmmyLua.lineBreakpointFilter");

    /**
     * Checks whether this integration handles line breakpoints in the file.
     * Any filter can veto placement. Filters must not depend on invocation order or perform I/O during editor updates.
     *
     * @return true to suppress EmmyLua line breakpoints in this file, or false to abstain
     */
    boolean suppressesBreakpoint(@NotNull Project project, @NotNull VirtualFile file);
}
