@echo off
if not exist out mkdir out
javac -encoding UTF-8 -cp "lib/*" -d out src\Main.java src\model\*.java src\dao\*.java src\ui\*.java src\util\*.java
java -cp "out;lib/*" Main
pause