@echo off

REM Set correct JDK 1.8 path
set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_261
set PATH=%JAVA_HOME%\bin;%PATH%

REM Verify Java version
echo === Verifying Java Version ===
java -version
javac -version

REM Run backend application
echo.
echo === Running Backend Application ===
echo Starting Spring Boot application...

REM Run with UTF-8 encoding and debug logging
mvn spring-boot:run -Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8 -Dlogging.level.com.hjl.manager=DEBUG -Dlogging.level.org.springframework.security=DEBUG
