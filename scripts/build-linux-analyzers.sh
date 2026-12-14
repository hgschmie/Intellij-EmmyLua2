#!/bin/bash
# Build Linux companions from the exact revision selected by the release packager.
set -euo pipefail
source_dir=$1
out=$2
revision=$(git -C "$source_dir" rev-parse HEAD)
for platform in amd64 arm64; do
    case "$platform" in
        amd64)
            folder=linux-x64
            cpu=x86_64
            image=sha256:544d4010f765adba2f996d292a7c7e17ba6e980e9e55752568d861fa292bd601
            checksum=5a1133ff103c71eb5120e2cc3de922733e7d8a26a98ae716397e8676adb367bf ;;
        arm64)
            folder=linux-arm64
            cpu=aarch64
            image=sha256:6757e19ce30d85d3a0bcbdcbdd629812e31e1ccc6e19a996e04a30777df51a8a
            checksum=b4cc788d63112b2749b40627e719eb5d3b8ed8f00c36d77189f4019cfe64bc9e ;;
    esac
    mkdir -p "$out/$folder" "$out/cache/$platform"
    git -C "$source_dir" archive "$revision" | docker run --rm -i --platform "linux/$platform" \
        -v "$out/cache/$platform:/cache" -v "$out/$folder:/output" \
        -e CARGO_HOME=/cache/cargo -e CARGO_TARGET_DIR=/cache/target -e RUSTUP_TOOLCHAIN=1.100.1 \
        "rust@$image" \
        bash -euc '
            mkdir /src && cd /src
            tar xf -
            cmake=cmake-3.31.6-linux-$1
            if [ ! -x "/cache/$cmake/bin/cmake" ]; then
                curl -fsSL "https://github.com/Kitware/CMake/releases/download/v3.31.6/$cmake.tar.gz" -o /tmp/cmake.tar.gz
                echo "$2  /tmp/cmake.tar.gz" | sha256sum -c -
                tar xzf /tmp/cmake.tar.gz -C /cache
            fi
            export CMAKE="/cache/$cmake/bin/cmake"
            cargo build --release --locked -p emmylua_ls
            /cache/target/release/emmylua_ls --version
            install -m 0755 /cache/target/release/emmylua_ls /output/emmylua_ls
            echo "$3" > /output/analyzer.lock
        ' build "$cpu" "$checksum" "$revision"
done
