# Local analyzer package

Run `bash scripts/build-module-patch.sh` from this repository on macOS arm64.
The expected layout is `<workspace>/upstream/Intellij-EmmyLua2` beside
`<workspace>/upstream/emmylua-analyzer-rust`, with shared build caches and the
LSP4IJ dependency beneath `<workspace>/dev` (`cache/` and `plugins/lsp4ij`).

`analyzer.lock` pins the analyzer revision. The packager builds the macOS arm64 server locally
and the two Linux servers in Docker (linux/amd64 and linux/arm64). Docker must support
both architectures. Linux build inputs and Cargo outputs are cached under
`build/linux-analyzers/cache`. Gradle assembles the three pinned servers into a single ZIP.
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

The macOS arm64, Linux amd64 and Linux arm64 servers include the workspace patches.
macOS Intel, Windows x64 and Windows ARM64 use the upstream 0.25.1 release binaries.
Every bundled server has a sibling `analyzer.lock` with its own source commit.
Analyzer downloads are cached by version to avoid reusing older releases.

This builds a package; it does not install it into an IDE. The Factorio plugin
has a separate `emmy-analyzer.lock` pin that must match before its next build.
