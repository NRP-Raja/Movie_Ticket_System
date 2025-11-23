@echo off
setlocal

echo ===================================================
echo Movie Ticket Booking System Launcher
echo ===================================================

REM Set JAVA_HOME
set "JAVA_HOME=C:\Program Files\Java\jdk-25"
set "PATH=%JAVA_HOME%\bin;%PATH%"

REM Try to find Maven
set "MAVEN_HOME=C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.3\plugins\maven\lib\maven3"
set "PATH=%MAVEN_HOME%\bin;%PATH%"

echo Checking for Maven...
call mvn -version
if %ERRORLEVEL% EQU 0 (
    echo Maven found. Running with Maven...
    call mvn javafx:run
    goto :end
)

echo Maven not found in PATH.
echo.

REM Try to auto-detect JavaFX
set "JAVAFX_LIB=C:\Users\LENOVO\OneDrive - The University of Northampton\2nd Year\Systems Design and Development\openjfx-25.0.1_windows-x64_bin-sdk\javafx-sdk-25.0.1\lib"

if exist "%JAVAFX_LIB%" (
    echo Found JavaFX at: %JAVAFX_LIB%
) else (
    echo Please enter the path to your JavaFX SDK "lib" folder.
    echo Example: C:\Program Files\Java\javafx-sdk-21.0.1\lib
    echo.
    set /p JAVAFX_LIB="Enter JavaFX Lib Path: "
)

if not exist "%JAVAFX_LIB%" (
    echo Error: Path does not exist.
    pause
    goto :end
)

echo.
echo Compiling...
dir /s /b src\*.java > sources.txt
javac --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml -d bin @sources.txt -cp "lib\*"
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed.
    del sources.txt
    pause
    goto :end
)
del sources.txt

echo Copying resources...
copy src\main\resources\styles.css bin\styles.css

echo.
echo Running...
java --module-path "%JAVAFX_LIB%" --add-modules javafx.controls,javafx.fxml -cp "bin;lib\*" com.mtbs.view.MainApp

:end
echo.
echo Exiting...
pause
