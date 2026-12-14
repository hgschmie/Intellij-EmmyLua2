#!/bin/sh
# Rebuild the missing Linux ARM64 library from the upstream 1.9.2 release sources.
set -eu
cd "$(dirname "$0")"
docker run --rm --platform linux/arm64 -v "$PWD:/out" \
    quay.io/pypa/manylinux_2_28_aarch64@sha256:daedec8eee37001857cff8e048a301ccb6b70ac8e3c7200b6c431a8748028e96 \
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
        ./lua -e "package.cpath = [[/tmp/build/emmy_core/?.so]]; assert(type(require([[emmy_core]]).tcpListen) == [[function]])"
        install -m 0644 /tmp/build/emmy_core/emmy_core.so /out/emmy_core.so
    '
