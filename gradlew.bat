@echo off
setlocal
set "APP_HOME=%~dp0"
set "GRADLE_VERSION=9.3.1"
set "GRADLE_HOME_DIR=%USERPROFILE%\.gradle\wrapper\manual\gradle-%GRADLE_VERSION%"
if not exist "%GRADLE_HOME_DIR%\bin\gradle.bat" (
  if not exist "%USERPROFILE%\.gradle\wrapper\manual" mkdir "%USERPROFILE%\.gradle\wrapper\manual"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$u='https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip'; $z=Join-Path $env:TEMP 'gradle-dist.zip'; Invoke-WebRequest $u -OutFile $z; Expand-Archive -Path $z -DestinationPath (Join-Path $env:USERPROFILE '.gradle\wrapper\manual') -Force"
)
call "%GRADLE_HOME_DIR%\bin\gradle.bat" -p "%APP_HOME%" %*
