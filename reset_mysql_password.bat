@echo off
color 0B
echo =======================================================
echo MySQL Root Password Reset Utility
echo This script will reset your password to: root
echo =======================================================

:: Check for Administrative Privileges
net session >nul 2>&1
if %errorLevel% NEQ 0 (
    echo.
    echo [ERROR] This script requires Administrator privileges!
    echo Please right-click "reset_mysql_password.bat" and select "Run as administrator".
    echo.
    pause
    exit /B
)

echo [Step 1] Stopping the running MySQL service...
net stop MySQL80 >nul 2>&1

echo [Step 2] Creating the password reset file...
echo ALTER USER 'root'@'localhost' IDENTIFIED BY 'root'; > C:\mysql-init.txt

echo [Step 3] Running MySQL daemon manually to apply the new password...
start /b "" "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe" --defaults-file="C:\ProgramData\MySQL\MySQL Server 8.0\my.ini" --init-file="C:\mysql-init.txt" --console >nul 2>&1

echo Please wait 15 seconds for the database to reset...
timeout /t 15 /nobreak

echo [Step 4] Stopping the manual MySQL daemon...
taskkill /F /IM mysqld.exe >nul 2>&1
timeout /t 2 /nobreak >nul

echo [Step 5] Cleaning up temporary files...
del C:\mysql-init.txt >nul 2>&1

echo [Step 6] Restarting the normal MySQL service...
net start MySQL80

echo.
echo =======================================================
echo [SUCCESS] Password reset complete!
echo Your MySQL 'root' password is now set to: root
echo You can close this window and try connecting in Workbench.
echo =======================================================
pause
