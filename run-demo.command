#!/bin/zsh

cd "$(dirname "$0")"

echo "Starting Query Crew Campus Activity Demo with MySQL..."
echo "When startup is complete, open: http://127.0.0.1:8080/"
echo ""

(sleep 8 && open "http://127.0.0.1:8080/") &

"/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn" spring-boot:run
