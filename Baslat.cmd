@echo off
setlocal
cd /d "%~dp0" || exit /b 1
if exist ".tools\jdk-25.0.4.1+1\bin\java.exe" set "JAVA_HOME=%CD%\.tools\jdk-25.0.4.1+1"
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
if exist ".tools\wrapper" set "MAVEN_USER_HOME=%CD%\.tools"
set "JAR=target\valilik-talep-yonetim-sistemi-1.0.0.jar"
if /i "%~1"=="build" goto build
if not exist "%JAR%" goto build
jar tf "%JAR%" | findstr /x "BOOT-INF/classes/static/index.html" >nul && goto run
:build
echo Web uygulamasi derleniyor. Ilk kurulum biraz surebilir.
call pnpm --dir web install --frozen-lockfile || goto error
call pnpm --dir web build || goto error
if exist ".tools\m2" set "MAVEN_ARGS=-Dmaven.repo.local=.tools/m2"
call mvnw.cmd -ntp package || goto error
:run
echo http://127.0.0.1:8080/ - Durdurmak icin Ctrl+C
java -Djava.awt.headless=false -jar "%JAR%" --spring.main.web-application-type=servlet --talep.open-browser=true
if errorlevel 1 goto error
exit /b 0
:error
echo Baslatilamadi. JDK 25, Node.js 24, pnpm ve 8080 portunu kontrol edin.
pause
exit /b 1
