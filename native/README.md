# Linux Lua debugger libraries

Both libraries come from the [EmmyLuaDebugger 1.9.2 source](https://github.com/EmmyLua/EmmyLuaDebugger/tree/078c4ade5e6521fbe72d1989e1dc8bf68c30243f). Upstream publishes only a Linux x64 binary. That binary crashed at Lua 5.2 shutdown in our Debian amd64 container. Building the same source with GCC let the interpreter exit cleanly.

To regenerate a library, run `sh native/rebuild-linux-debugger.sh x64` or `sh native/rebuild-linux-debugger.sh arm64` with Docker. The recipe verifies the upstream tarball, builds a shared library, then loads the module in Lua 5.2 and checks that the interpreter exits cleanly. The plugin includes the resulting files so a normal Gradle build can package them on any host.
