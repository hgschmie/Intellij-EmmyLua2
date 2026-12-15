# Linux Lua debugger libraries

Both libraries come from the [EmmyLuaDebugger 1.9.2 source](https://github.com/EmmyLua/EmmyLuaDebugger/tree/078c4ade5e6521fbe72d1989e1dc8bf68c30243f). Upstream publishes only a Linux x64 binary. That binary crashed at Lua 5.2 shutdown in our Debian amd64 container. Building the same source with GCC let the interpreter exit cleanly.

To regenerate a library, run `sh native/rebuild-linux-debugger.sh x64` or `sh native/rebuild-linux-debugger.sh arm64` with Docker. The recipe verifies the upstream tarball, builds a shared library, then loads the module in Lua 5.2 and checks that the interpreter exits cleanly. The plugin includes the resulting files so a normal Gradle build can package them on any host.

## Windows Lua debugger libraries

The x64 and ARM64 `emmy_core.dll` files use the same EmmyLuaDebugger 1.9.2 revision as the Linux libraries. Both were cross-compiled with clang-cl for the Windows MSVC targets using the static Visual C++ runtime. Each passed a breakpoint, local inspection and continue test in Windows Lua 5.2.4 under Wine 11. For standalone Windows ARM64 Lua, change the generated snippet’s debugger directory from `windows/x64` to `windows/arm64`. FDE launches Factorio through the game's own DAP server.
