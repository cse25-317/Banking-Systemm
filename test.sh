#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p target/tests
javac -d target/tests $(find src/main/java -name '*.java' ! -name BankApplication.java) tests/BankTest.java
java -cp target/tests BankTest
