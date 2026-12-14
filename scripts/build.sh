#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
exec scala-cli --power package scripts/aoc.scala --native --server=false -o aoc --force
