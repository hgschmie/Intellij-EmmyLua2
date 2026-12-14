#!/bin/sh
# Rebuild a Linux debugger from the pinned upstream 1.9.2 sources.
set -eu
cd "$(dirname "$0")"
case ${1:-} in
    x64)
        platform=amd64
        image=quay.io/pypa/manylinux_2_28_x86_64@sha256:a68affc83eb85ea2d53c3ae9a72166148da53633b0a0e78b09b4ada08d958f5e ;;
    arm64)
        platform=arm64
        image=quay.io/pypa/manylinux_2_28_aarch64@sha256:daedec8eee37001857cff8e048a301ccb6b70ac8e3c7200b6c431a8748028e96 ;;
    *) echo "Usage: sh $0 x64|arm64" >&2; exit 2 ;;
esac
docker run --rm --platform "linux/$platform" -v "$PWD/linux-$1:/out" "$image" \
    bash -euc '
        cd /tmp
        curl -fsSL https://codeload.github.com/EmmyLua/EmmyLuaDebugger/tar.gz/refs/tags/1.9.2 -o src.tar.gz
        echo "6632e518d7f35e2f3a931964c50767fcaf9fea4cf590c00c747dc77e9a49560f  src.tar.gz" | sha256sum -c -
        tar xzf src.tar.gz
        # The 1.9.2 loader uses INT_MAX without including <climits>.
        cmake -S EmmyLuaDebugger-1.9.2 -B build -DCMAKE_POLICY_VERSION_MINIMUM=3.5 \
            -DCMAKE_BUILD_TYPE=Release -DCMAKE_CXX_FLAGS="-include climits" -DEMMY_CORE_VERSION=1.9.2
        cmake --build build --target emmy_core --parallel 4
        strip build/emmy_core/emmy_core.so
        cd EmmyLuaDebugger-1.9.2/third-party/lua-5.2.4/src
        make -j4 all MYCFLAGS=-DLUA_USE_DLOPEN MYLDFLAGS=-Wl,-E MYLIBS=-ldl
        ./lua -e "package.cpath = [[/tmp/build/emmy_core/?.so]]; local dbg = require([[emmy_core]]); assert(dbg.tcpListen([[127.0.0.1]], 0)); dbg.stop()"
        install -m 0644 /tmp/build/emmy_core/emmy_core.so /out/emmy_core.so
    '
