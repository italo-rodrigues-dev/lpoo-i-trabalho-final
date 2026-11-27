@echo off
cd /d "%~dp0"

where javac >nul 2>&1
if errorlevel 1 (
    echo ERRO: o comando javac nao foi encontrado. Instale um JDK 17 ou 21 e abra um novo terminal.
    pause
    exit /b 1
)

if exist build rmdir /s /q build
mkdir build\classes build\test
if not exist dist mkdir dist

if exist dist\LocadoraVeiculos.jar del dist\LocadoraVeiculos.jar
if exist dist\LocadoraVeiculos.jar (
    echo ERRO: nao foi possivel apagar o jar antigo. Feche o programa se ele estiver aberto.
    pause
    exit /b 1
)

javac -encoding UTF-8 -sourcepath src -d build\classes src\locadora\ui\Principal.java
if errorlevel 1 (
    echo ERRO ao compilar. Leia as mensagens acima.
    pause
    exit /b 1
)

where jar >nul 2>&1
if errorlevel 1 (
    echo Comando jar nao encontrado, usando o modulo jdk.jartool do Java.
    java --module jdk.jartool/sun.tools.jar.Main --create --file dist\LocadoraVeiculos.jar --manifest MANIFEST.MF -C build\classes .
) else (
    jar cfm dist\LocadoraVeiculos.jar MANIFEST.MF -C build\classes .
)
if errorlevel 1 (
    echo ERRO ao gerar o jar.
    pause
    exit /b 1
)

echo.
echo Jar gerado: dist\LocadoraVeiculos.jar
echo.

javac -encoding UTF-8 -cp build\classes -sourcepath teste -d build\test teste\locadora\teste\TesteModelo.java teste\locadora\ui\TesteUi.java
java -cp build\classes;build\test locadora.teste.TesteModelo

pause