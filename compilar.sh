#!/bin/sh
# Compila o projeto, roda os testes de console e gera dist/LocadoraVeiculos.jar (requer JDK 8 ou superior)
set -e
rm -rf build && mkdir -p build/classes build/test dist
find src -name "*.java" > build/fontes.txt
javac -encoding UTF-8 -d build/classes @build/fontes.txt
find teste -name "*.java" > build/fontes-teste.txt
javac -encoding UTF-8 -cp build/classes -d build/test @build/fontes-teste.txt
jar cfm dist/LocadoraVeiculos.jar MANIFEST.MF -C build/classes .
java -cp build/classes:build/test locadora.teste.TesteModelo
echo "Pronto: dist/LocadoraVeiculos.jar  (executar com: java -jar dist/LocadoraVeiculos.jar)"
