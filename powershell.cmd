@echo off
where pwsh >nul 2>&1
if %ERRORLEVEL%==0 (
  pwsh %*
  exit /b %ERRORLEVEL%
)
if exist "C:\Windows\System32\WindowsPowerShell\v1.0\powershell.exe" (
  "C:\Windows\System32\WindowsPowerShell\v1.0\powershell.exe" %*
  exit /b %ERRORLEVEL%
)
echo PowerShell not found. Install PowerShell or add it to PATH.
exit /b 1
