#!/usr/bin/env bash
# check.sh: builds every module and page, then runs every browser check.
cd "$(dirname "$0")"; mkdir -p target
mvn -q -o install > target/build.txt 2>&1 || { grep ERROR target/build.txt | head -20; exit 1; }
bash checks/browser-checks/all.sh
