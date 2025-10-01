@echo off
echo Starting Git Profile Manager...
echo Current directory: %CD%
echo.
echo Checking Maven...
mvn -version
echo.
echo Checking Java...
java -version
echo.
echo Compiling project...
mvn compile
echo.
echo Starting application...
mvn exec:java -Dexec.mainClass="com.gitprofilemanager.GitProfileManagerApp"
echo.
echo Application finished.
pause
