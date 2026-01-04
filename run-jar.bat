@echo off

REM Run the Spring Boot application with UTF-8 encoding
java -Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8 -jar target/java-manager-1.0-SNAPSHOT.jar
