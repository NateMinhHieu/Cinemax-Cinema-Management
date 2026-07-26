#!/bin/bash
# Script biên dịch lại và chạy SeedData để sinh dữ liệu mẫu vào cinema.db
set -e
cd "$(dirname "$0")"

echo "== Đang xóa bản biên dịch cũ (nếu có) để đảm bảo dùng đúng code mới nhất... =="
rm -rf out

echo "== Đang biên dịch... =="
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -cp "lib/sqlite-jdbc.jar" -d out @sources.txt
rm -f sources.txt

echo "== Đang sinh dữ liệu mẫu vào cinema.db... =="
java -Dfile.encoding=UTF-8 -cp "out:lib/sqlite-jdbc.jar" com.cinema.SeedData
