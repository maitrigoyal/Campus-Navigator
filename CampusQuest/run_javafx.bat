@echo off
setlocal enabledelayedexpansion

REM ============================================================
REM  CampusQuest – JavaFX Build & Run Script (Beginner Friendly)
REM ============================================================
REM  This script tries to find Java automatically.
REM  If it fails, you can set the paths manually below.
REM ============================================================

REM ---- MANUAL CONFIGURATION (Only if auto-detect fails) ----
set MANUAL_JAVA_HOME=
set JAVAFX_HOME=%~dp0javafx-sdk-21.0.2
set USE_JDK8=false

REM ---- AUTO-DETECT JDK ----
set JAVA_EXE=
set JAVAC_EXE=

echo  [Searching for Java...]

REM 1. Check if java/javac are already on PATH
where java >nul 2>&1
if %errorlevel% == 0 (
    set JAVA_EXE=java
)
where javac >nul 2>&1
if %errorlevel% == 0 (
    set JAVAC_EXE=javac
)

REM 2. Check common paths if NOT on path
if "!JAVA_EXE!"=="" (
    for %%P in (
        "C:\Program Files\Java\jdk1.8.0_*"
        "C:\Program Files\Java\jdk-*"
        "C:\Program Files\BlueJ\jdk"
        "C:\Program Files\Eclipse Adoptium\jdk-*"
    ) do (
        if exist "%%~P\bin\java.exe" (
            set JAVA_EXE="%%~P\bin\java.exe"
            set JAVAC_EXE="%%~P\bin\javac.exe"
            echo  [Found Java at: %%~P]
            goto :found_java
        )
    )
)

:found_java
if "!JAVA_EXE!"=="" (
    echo.
    echo  [ERROR] Could not find Java! 
    echo  Please install JDK 8 or higher.
    echo  If installed, set MANUAL_JAVA_HOME in this file.
    pause
    exit /b 1
)

REM ---- CONFIGURATION ----
set SRC_DIR=src
set BIN_DIR=bin
set MAIN_CLASS=com.campusquest.ui.CampusNavigatorApp

echo.
echo  ====================================================
echo   CampusQuest ^| JavaFX Desktop App
echo  ====================================================
echo.

REM Create bin directory
if not exist %BIN_DIR% mkdir %BIN_DIR%

REM Determine if we need JavaFX modules (JDK 11+)
"!JAVA_EXE!" -version 2>&1 | findstr /i "1.8." > nul
if %errorlevel% == 0 (
    set USE_JDK8=true
    echo  [Mode] Using JDK 8 (JavaFX Built-in)
) else (
    echo  [Mode] Using JDK 11+ (Standard)
)

if "%USE_JDK8%"=="true" (
    echo [Step 1/2] Compiling...
    "!JAVAC_EXE!" -d %BIN_DIR% -sourcepath %SRC_DIR% ^
        %SRC_DIR%\com\campusquest\*.java ^
        %SRC_DIR%\com\campusquest\ui\*.java
    if errorlevel 1 ( echo. & echo [ERROR] Compilation failed! & pause & exit /b 1 )

    echo [Step 2/2] Copying CSS resource...
    if not exist %BIN_DIR%\com\campusquest\ui mkdir %BIN_DIR%\com\campusquest\ui
    copy /Y %SRC_DIR%\com\campusquest\ui\styles.css %BIN_DIR%\com\campusquest\ui\styles.css >nul

    echo.
    echo [Launching] CampusQuest...
    "!JAVA_EXE!" -cp %BIN_DIR% %MAIN_CLASS%
) else (
    REM Check JavaFX
    if not exist "%JAVAFX_HOME%\lib" (
        echo.
        echo  [INFO] Setting up for Java 11+...
        echo  [ERROR] JavaFX SDK not found at: %JAVAFX_HOME%
        echo.
        echo  1. Download JavaFX SDK from: https://gluonhq.com/products/javafx/
        echo  2. Extract it to C:\javafx-sdk-21 (or edit JAVAFX_HOME in this script)
        echo.
        pause
        exit /b 1
    )

    set FX_MODS=javafx.controls,javafx.fxml
    set FX_PATH=%JAVAFX_HOME%\lib

    echo [Step 1/2] Compiling...
    "!JAVAC_EXE!" --module-path "%FX_PATH%" --add-modules %FX_MODS% ^
          -d %BIN_DIR% -sourcepath %SRC_DIR% ^
          %SRC_DIR%\com\campusquest\*.java ^
          %SRC_DIR%\com\campusquest\ui\*.java
    if errorlevel 1 ( echo. & echo [ERROR] Compilation failed! & pause & exit /b 1 )

    echo [Step 2/2] Copying CSS resource...
    if not exist %BIN_DIR%\com\campusquest\ui mkdir %BIN_DIR%\com\campusquest\ui
    copy /Y %SRC_DIR%\com\campusquest\ui\styles.css %BIN_DIR%\com\campusquest\ui\styles.css >nul

    echo.
    echo [Launching] CampusQuest...
    "!JAVA_EXE!" --module-path "%FX_PATH%" --add-modules %FX_MODS% ^
         -cp %BIN_DIR% %MAIN_CLASS%
)

echo.
echo [Done] CampusQuest exited.
pause

