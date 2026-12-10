@echo off
title DPRMS - Start MySQL 8 and Tomcat 10.1
echo Starting MySQL 8.4.9 on port 3306...
start "DPRMS MySQL 8" /MIN "C:\dprms-servers\mysql\PFiles64\MySQL\MySQL Server 8.4\bin\mysqld.exe" --basedir="C:\dprms-servers\mysql\PFiles64\MySQL\MySQL Server 8.4" --datadir="C:\dprms-servers\mysql-data" --port=3306

timeout /t 3 /nobreak >nul

echo Starting Apache Tomcat 10.1.63 on port 8080...
set "JAVA_HOME=C:\Program Files\Java\jdk-24"
set "CATALINA_HOME=C:\dprms-servers\apache-tomcat-10.1.63"
start "DPRMS Tomcat 10" /MIN cmd /c ""C:\dprms-servers\apache-tomcat-10.1.63\bin\catalina.bat" run"

timeout /t 4 /nobreak >nul
echo Opening http://localhost:8080/dprms/
start "" "http://localhost:8080/dprms/"
