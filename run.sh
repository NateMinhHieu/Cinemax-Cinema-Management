#!/bin/bash
# Script biên dịch và chạy chương trình trên Linux/Mac
set -e
cd "$(dirname "$0")"

echo "== Đang xóa bản biên dịch cũ (nếu có)... =="
rm -rf out

echo "== Đang biên dịch... =="
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d out @sources.txt
rm -f sources.txt

echo "== Đang chạy chương trình... =="
java -Dfile.encoding=UTF-8 -cp "out:lib/sqlite-jdbc.jar" com.cinema.Main
