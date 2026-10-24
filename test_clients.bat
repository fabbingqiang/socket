@echo off
chcp 65001 >nul
echo 启动11个客户端测试线程池...
echo 线程池大小为10，第11个应该被拒绝或排队

start "Client1" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client2" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client3" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client4" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client5" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client6" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client7" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client8" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client9" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

start "Client10" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"
ping -n 1 127.0.0.1 >nul

echo.
echo 第11个客户端（应该被拒绝或排队）：
start "Client11" cmd /k "java -cp target/socket-1.0-SNAPSHOT.jar com.itheima.client.Client"

echo.
echo 11个客户端已启动，请查看各个窗口
pause
