@echo off
REM Script bien dich va chay chuong trinh tren Windows
cd /d "%~dp0"
echo Thu muc lam viec: %cd%

echo == Dang xoa ban bien dich cu (neu co)... ==
if exist out rmdir /s /q out

echo == Dang bien dich... ==
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib\sqlite-jdbc.jar" -d out @sources.txt
if errorlevel 1 (
    echo BIEN DICH THAT BAI. Xem loi phia tren.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt

echo == Dang chay chuong trinh... ==
java -Dfile.encoding=UTF-8 -cp "out;lib\sqlite-jdbc.jar" com.cinema.Main
pause
