@echo off
chcp 65001 >nul
cd /d "%~dp0"
if not exist "lib\mssql-jdbc.jar" (
    echo Chua co file lib\mssql-jdbc.jar. Hay xem lib\HUONG_DAN_THEM_DRIVER.txt
    pause
    exit /b 1
)
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -cp "lib\*" -sourcepath src -d out src\view\MainFrame.java
if errorlevel 1 (
    echo Bien dich that bai.
    pause
    exit /b 1
)
java -Dfile.encoding=UTF-8 -cp "out;lib\*" view.MainFrame
pause
