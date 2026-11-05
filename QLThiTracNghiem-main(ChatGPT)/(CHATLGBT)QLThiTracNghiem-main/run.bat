@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
where javac >nul 2>nul
if errorlevel 1 (
  echo Can cai JDK 17 va them javac vao PATH. Xem README.md.
  pause
  exit /b 1
)
if not exist out mkdir out
javac --release 17 -encoding UTF-8 -Xlint:all -d out src\tracnghiem\*.java
if errorlevel 1 (
  pause
  exit /b 1
)
java -Dfile.encoding=UTF-8 -cp out tracnghiem.Main %*
pause
