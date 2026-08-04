@echo off
echo Compiling
cd src
echo [1/3] Compiling MainWindow.java
javac -d ../bin MainWindow.java
echo [2/3] Compiling ThinkChatServer.java
javac -d ../bin ThinkChatServer.java
echo [3/3] Running MainWindow.class
cd ../bin
java MainWindow
cd ..
@echo on