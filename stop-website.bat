@echo off
echo Stopping Apache Tomcat 10.1.63...
set "JAVA_HOME=C:\Program Files\Java\jdk-24"
set "CATALINA_HOME=C:\dprms-servers\apache-tomcat-10.1.63"
call "C:\dprms-servers\apache-tomcat-10.1.63\bin\shutdown.bat"

echo Stopping MySQL 8.4.9...
"C:\dprms-servers\mysql\PFiles64\MySQL\MySQL Server 8.4\bin\mysqladmin.exe" -u root -proot shutdown

echo DPRMS servers stopped.
pause
