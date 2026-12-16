@echo off
chcp 65001 > nul
if not exist db.properties (
    copy db.properties.example db.properties > nul
    echo [THONG BAO] Da tao file db.properties. Vui long kiem tra lai chuoi ket noi SQL Server!
    notepad db.properties
    pause
)
if not exist out mkdir out
javac -encoding UTF-8 -d out src\model\*.java src\util\*.java src\dao\*.java src\ui\*.java src\Main.java
start javaw --enable-native-access=ALL-UNNAMED "-Dfile.encoding=UTF-8" -cp "out;lib/*" Main