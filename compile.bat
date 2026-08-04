@echo off
cd src
echo [1/2] Compiling MainWindow.java
javac -d ../bin MainWindow.java
echo [2/2] Compiling ThinkChatServer.java
javac -d ../bin ThinkChatServer.java
cd ..
@echo on