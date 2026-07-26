@echo off
REM Script bien dich lai va chay SeedData de sinh du lieu mau vao cinema.db
cd /d "%~dp0"

echo == Dang xoa ban bien dich cu (neu co) de dam bao dung code moi nhat... ==
if exist out rmdir /s /q out

echo == Dang bien dich... ==
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib\sqlite-jdbc.jar" -d out @sources.txt
if errorlevel 1 (
    echo BIEN DICH THAT BAI.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt

echo == Dang sinh du lieu mau vao cinema.db... ==
java -Dfile.encoding=UTF-8 -cp "out;lib\sqlite-jdbc.jar" com.cinema.SeedData
pause
