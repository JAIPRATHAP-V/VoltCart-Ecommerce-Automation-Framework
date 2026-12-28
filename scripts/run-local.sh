#!/usr/bin/env bash
# Compiles and runs the UI + database suite WITHOUT Maven (REST Assured and Cucumber are excluded).
# Usage: SELENIUM_LIB=/dir/of/selenium-jars TESTNG_JAR=/path/testng.jar [EXTRA_CP=jdbc.jar] scripts/run-local.sh [-Dkey=value ...]
set -euo pipefail
cd "$(dirname "$0")/.."
CP="$TESTNG_JAR:$(find "$SELENIUM_LIB" -name '*.jar' | tr '\n' ':')${EXTRA_CP:-}"
rm -rf target/local && mkdir -p target/local
javac -Xlint:deprecation -d target/local -cp "$CP" $(find src/main/java src/test/java/com/shop/tests -name '*.java')
java "$@" -cp "target/local:src/main/resources:$CP" org.testng.TestNG -usedefaultlisteners false -listener org.testng.reporters.XMLReporter,org.testng.reporters.EmailableReporter2,org.testng.reporters.JUnitReportReporter -d reports/testng "${SUITE:-testng.xml}"
