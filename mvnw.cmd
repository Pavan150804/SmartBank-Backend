@REM ----------------------------------------------------------------------------
@REM Maven Start Up Batch script
@REM ----------------------------------------------------------------------------

@IF "%DEBUG%" == "" @ECHO OFF
@SETLOCAL

SET ERROR_CODE=0

@REM Set local scope for the variables with windows NT shell
IF "%OS%"=="Windows_NT" @SETLOCAL

@REM Find java.exe
IF DEFINED JAVA_HOME GOTO checkJavaCmd
SET JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
IF %ERRORLEVEL% EQU 0 GOTO init

GOTO checkJdkPaths

:checkJavaCmd
SET JAVA_EXE="%JAVA_HOME%\bin\java.exe"
IF EXIST %JAVA_EXE% GOTO init

:checkJdkPaths
IF EXIST "C:\Users\%USERNAME%\.jdks\openjdk-26\bin\java.exe" (
    SET "JAVA_HOME=C:\Users\%USERNAME%\.jdks\openjdk-26"
    SET "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
    GOTO init
)
IF EXIST "C:\Program Files\Java\jdk-17\bin\java.exe" (
    SET "JAVA_HOME=C:\Program Files\Java\jdk-17"
    SET "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
    GOTO init
)

:init
@REM Decide how to startup plain Maven or downloaded Maven wrapper
SET MAVEN_HOME=%~dp0.mvn\wrapper\maven-bin
SET "MAVEN_CMD_LINE_ARGS=%*"

IF EXIST "%MAVEN_HOME%\bin\mvn.cmd" (
    "%MAVEN_HOME%\bin\mvn.cmd" %MAVEN_CMD_LINE_ARGS%
    GOTO end
)

@REM Attempt standard mvn
mvn %MAVEN_CMD_LINE_ARGS%

:end
@IF "%OS%"=="Windows_NT" @ENDLOCAL
@EXIT /B %ERRORLEVEL%
