@echo off
echo ========================================
echo  Administrador de tareas Pro - Mejorado
echo ========================================
echo.
echo Compilando proyecto...
javac -cp "lib-sqlite-jdbc.jar;slf4j-api.jar;slf4j-simple.jar" src\*.java

if %errorlevel% equ 0 (
    echo Compilacion exitosa. Ejecutando aplicacion...
    echo.
    java -cp "lib-sqlite-jdbc.jar;slf4j-api.jar;slf4j-simple.jar;src" EnhancedTaskApp
) else (
    echo Error en la compilacion.
    pause
)
