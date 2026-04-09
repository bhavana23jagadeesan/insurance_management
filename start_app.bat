@echo off
color 0A
echo ===========================================
echo Starting Insurance System (NextGen)
echo ===========================================

:: Create folders if they don't exist
if not exist lib mkdir lib
if not exist bin mkdir bin

:: Download MySQL JDBC Driver if missing
if not exist "lib\mysql-connector-j-8.0.33.jar" (
    echo [1/3] Downloading MySQL JDBC Driver... (This only happens once!)
    powershell -Command "Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar' -OutFile 'lib\mysql-connector-j-8.0.33.jar'"
) else (
    echo [1/3] MySQL JDBC driver is ready.
)

:: Compile the Java code
echo [2/3] Compiling Java source files...
javac -d bin -sourcepath src -cp "lib\mysql-connector-j-8.0.33.jar" src\MainGUI.java src\InsuranceManagementSystem.java src\InsuranceWebApp.java
if %errorlevel% neq 0 (
    color 0C
    echo.
    echo [ERROR] There was a problem compiling the Java code! Look at the errors above.
    pause
    exit /b
)

:: Run the Java code
echo [3/3] Starting the application dashboard...
echo.
java -cp "bin;lib\mysql-connector-j-8.0.33.jar" MainGUI

pause
