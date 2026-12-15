# Local analyzer package

Run `bash scripts/build-module-patch.sh` from this repository on macOS arm64.
The expected layout is `<workspace>/upstream/Intellij-EmmyLua2` beside
`<workspace>/upstream/emmylua-analyzer-rust`, with shared build caches and the
LSP4IJ dependency beneath `<workspace>/dev` (`cache/` and `plugins/lsp4ij`).

`analyzer.lock` pins the analyzer revision. The packager takes the six staged servers described below.
It verifies the plugin version, embedded pin, and native server hash, then
replaces the generated verification copy at
`build/prepared/IntelliJ-EmmyLua2` in this repository.
Build and routing-test logs are written automatically to `build/logs/`.
To include the native restart check, run
`bash scripts/test-routing.sh -PruntimeProbeBinary=/absolute/path/to/emmylua_ls --rerun`.
It records the test project's original and replacement PIDs in
`build/reports/runtime-probe/runtime-pids.txt` after verifying that both processes exit.
The isolated build home and temporary files are in `<workspace>/dev/build-home`
and `<workspace>/dev/tmp`; analyzer outputs remain in its own `target/` directory.

Stage the six patched servers under `build/patched-analyzers/<platform>/`, or set
`PATCHED_ANALYZER_DIR` to the extracted `IntelliJ-EmmyLua2/server` directory
of a release with the same analyzer pin. Use `darwin-{arm64,x64}`,
`linux-{arm64,x64}` and `win32-{arm64,x64}`. Each directory contains the target
executable and its source revision in `analyzer.lock`. For a new pin, build
`emmylua_ls` from the pinned checkout with Cargo for macOS, the existing Linux
build script for Linux, and cargo-xwin for the two Windows MSVC targets.
Every bundled server has a sibling `analyzer.lock` with its own source commit.
Analyzer downloads are cached by version to avoid reusing older releases.

This builds a package; it does not install it into an IDE. The Factorio plugin
has a separate `emmy-analyzer.lock` pin that must match before its next build.
