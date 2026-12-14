# Linux ARM64 Lua debugger library

EmmyLuaDebugger 1.9.2 publishes a Linux x64 library. The ARM64 library here is built from the same [upstream source](https://github.com/EmmyLua/EmmyLuaDebugger/tree/078c4ade5e6521fbe72d1989e1dc8bf68c30243f). Keeping this release input beside its build recipe lets the plugin build on hosts without a Linux toolchain. Run `sh native/linux-arm64/rebuild.sh` with Docker to rebuild it and load it in Lua 5.2 before replacing the file.
