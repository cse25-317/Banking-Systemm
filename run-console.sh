#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p target/console
javac -d target/console $(find src/main/java -name '*.java' ! -name BankApplication.java)
java -cp target/console view.ConsoleUI
