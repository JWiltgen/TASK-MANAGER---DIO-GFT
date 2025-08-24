@echo off
REM Batch script to compile and run MainUI.java with JavaFX on Windows

REM Set the path to your JavaFX SDK (update this if your path is different)
set JAVAFX_SDK="C:\javafx-sdk-24.0.2"
set JAVAFX_LIB=%JAVAFX_SDK%\lib

REM Compile MainUI.java and all sources in src
javac --module-path %JAVAFX_LIB% --add-modules javafx.controls,javafx.fxml -cp "lib\mysql-connector-j-9.3.0.jar" -d bin src\MainUI.java src\db\DatabaseManager.java src\model\Board.java src\model\Coluna.java src\model\Card.java src\service\BoardService.java src\service\CardService.java src\App.java

REM Run the JavaFX application
cd bin
java --module-path %JAVAFX_LIB% --add-modules javafx.controls,javafx.fxml -cp ".;..\lib\mysql-connector-j-9.3.0.jar" MainUI
cd ..

pause
    