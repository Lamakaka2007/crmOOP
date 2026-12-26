@echo off
rem Demo rejimi. Pilot ucun start-pilot.bat, PostgreSQL ucun start-postgres.bat
cd /d "%~dp0"
if not defined APP_PROFILE set "APP_PROFILE=default"
if exist "%USERPROFILE%\.jdks\openjdk-25.0.2\bin\java.exe" set "JAVA_HOME=%USERPROFILE%\.jdks\openjdk-25.0.2"
if not defined JAVA_HOME (
  echo Java 25 tapilmadi. JDK 25 qurasdirin ve JAVA_HOME teyin edin.
  pause
  exit /b 1
)
if not exist "target\avtoservis-crm-0.0.1-SNAPSHOT.jar" (
  echo Ilk defe yigilir, bir nece deqiqe ceke biler...
  call "%~dp0mvnw.cmd" -q -DskipTests package
  if errorlevel 1 ( pause & exit /b 1 )
)
echo.
echo   Unvan: http://localhost:8080
echo   Dayandirmaq ucun Ctrl+C
echo.
"%JAVA_HOME%\bin\java.exe" -jar "target\avtoservis-crm-0.0.1-SNAPSHOT.jar" --spring.profiles.active=%APP_PROFILE%
pause
