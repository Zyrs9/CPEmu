@echo off
setlocal EnableDelayedExpansion

cd /d "%~dp0"

echo Detecting environment: %OS% (%PROCESSOR_ARCHITECTURE%)

set "JAVAC_EXE="
set "JAVA_EXE="
set "JAVAFX_LIB_FOUND="
set "JAVA_MAJOR="

if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" if exist "%JAVA_HOME%\bin\java.exe" (
        set "JAVAC_EXE=%JAVA_HOME%\bin\javac.exe"
        set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
    )
)

if not defined JAVAC_EXE (
    for /f "delims=" %%I in ('where javac 2^>nul') do (
        if not defined JAVAC_EXE (
            for %%P in ("%%I") do (
                if exist "%%~dpPjava.exe" (
                    set "JAVAC_EXE=%%I"
                    set "JAVA_EXE=%%~dpPjava.exe"
                )
            )
        )
    )
)

if not defined JAVAC_EXE (
    for %%D in ("C:\Program Files\Java" "C:\Program Files\OpenLogic" "C:\Program Files\Eclipse Adoptium" "C:\Program Files\Microsoft") do (
        if exist %%~D (
            for /d %%K in ("%%~D\jdk*") do (
                if not defined JAVAC_EXE if exist "%%~K\bin\javac.exe" if exist "%%~K\bin\java.exe" (
                    set "JAVAC_EXE=%%~K\bin\javac.exe"
                    set "JAVA_EXE=%%~K\bin\java.exe"
                )
            )
        )
    )
)

if not defined JAVAC_EXE (
    echo Error: JDK ^(javac/java^) not found. Please install JDK 8 ^(with JavaFX^) or JDK 11+ with JavaFX SDK.
    exit /b 1
)

call :detect_version

set "USE_MODULES=0"
if "!JAVA_MAJOR!"=="8" (
    for %%P in ("%JAVA_EXE%") do for %%R in ("%%~dpP..") do set "JDK_ROOT=%%~fR"
    if not exist "!JDK_ROOT!\jre\lib\ext\jfxrt.jar" if not exist "!JDK_ROOT!\lib\ext\jfxrt.jar" (
        call :find_javafx_sdk
        if defined JAVAFX_LIB_FOUND set "USE_MODULES=1"
    )
) else (
    set "USE_MODULES=1"
    call :find_javafx_sdk
    if not defined JAVAFX_LIB_FOUND (
        for %%D in ("C:\Program Files\OpenLogic" "C:\Program Files\Java") do (
            if exist %%~D (
                for /d %%K in ("%%~D\jdk*8*") do (
                    if exist "%%~K\jre\lib\ext\jfxrt.jar" if exist "%%~K\bin\javac.exe" (
                        set "JAVAC_EXE=%%~K\bin\javac.exe"
                        set "JAVA_EXE=%%~K\bin\java.exe"
                        set "JAVA_MAJOR=8"
                        set "USE_MODULES=0"
                    )
                )
            )
        )
    )
)

if "!USE_MODULES!"=="1" if not defined JAVAFX_LIB_FOUND (
    echo Error: JavaFX SDK not found for JDK !JAVA_MAJOR!.
    echo Set JAVAFX_LIB to your JavaFX SDK lib directory or install JDK 8 with bundled JavaFX.
    exit /b 1
)

echo Using Java !JAVA_MAJOR!: "!JAVA_EXE!"
if "!USE_MODULES!"=="1" echo Using JavaFX SDK: "!JAVAFX_LIB_FOUND!"

if not exist "out\images" mkdir "out\images"
set "SOURCES_FILE=%TEMP%\cpemu_sources_%RANDOM%.txt"
(for /r "src" %%F in (*.java) do (
    set "SRC_PATH=%%F"
    echo "!SRC_PATH:\=/!"
)) > "%SOURCES_FILE%"

echo Compiling CPEmu...
if "!USE_MODULES!"=="1" (
    "%JAVAC_EXE%" -encoding UTF-8 --module-path "!JAVAFX_LIB_FOUND!" --add-modules javafx.controls,javafx.fxml -d out @"%SOURCES_FILE%"
) else (
    "%JAVAC_EXE%" -encoding UTF-8 -d out @"%SOURCES_FILE%"
)
set "BUILD_ERR=%ERRORLEVEL%"
del /q "%SOURCES_FILE%" >nul 2>&1
if not "!BUILD_ERR!"=="0" (
    echo Build failed.
    exit /b !BUILD_ERR!
)

copy /y "src\*.fxml" "out\" >nul
copy /y "src\*.css" "out\" >nul
copy /y "src\images\*.png" "out\images\" >nul

echo Starting CPEmu...
if "!USE_MODULES!"=="1" (
    "%JAVA_EXE%" --module-path "!JAVAFX_LIB_FOUND!" --add-modules javafx.controls,javafx.fxml -cp out CPEmuApp
) else (
    "%JAVA_EXE%" -cp out CPEmuApp
)
exit /b %ERRORLEVEL%

:detect_version
for /f "tokens=3" %%V in ('""!JAVA_EXE!" -version 2>&1 | findstr /i "version""') do (
    set "VER_RAW=%%~V"
)
for /f "tokens=1,2 delims=." %%A in ("!VER_RAW!") do (
    if "%%A"=="1" (
        set "JAVA_MAJOR=%%B"
    ) else (
        set "JAVA_MAJOR=%%A"
    )
)
goto :eof

:find_javafx_sdk
if defined JAVAFX_LIB if exist "%JAVAFX_LIB%\javafx.controls.jar" (
    set "JAVAFX_LIB_FOUND=%JAVAFX_LIB%"
    goto :eof
)
for %%B in ("C:\Program Files\Java" "C:\Java" "%USERPROFILE%") do (
    if exist %%~B (
        for /d %%J in ("%%~B\javafx-sdk*") do (
            if not defined JAVAFX_LIB_FOUND if exist "%%~J\lib\javafx.controls.jar" (
                set "JAVAFX_LIB_FOUND=%%~J\lib"
            )
        )
    )
)
goto :eof
