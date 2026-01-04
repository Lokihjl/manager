@echo off

echo =======================================
echo Java Manager 项目一键启动脚本
echo =======================================
echo.
echo 该脚本将启动以下服务：
echo   1. 后端Spring Boot服务
   2. 前端Vue服务
echo.
echo 服务启动后，请勿关闭命令窗口！
echo.

set /p choice=是否继续启动服务？(Y/N): 
if /i "%choice%" neq "y" (
    echo 脚本已取消执行
    pause
    exit /b 0
)

echo.
echo =======================================
echo 正在启动服务...
echo =======================================
echo.

REM 启动后端服务
echo 启动后端Spring Boot服务...
start "后端服务" cmd /k "cd /d %~dp0 && set JAVA_HOME=C:\Program Files\Java\jdk1.8.0_261 && set PATH=%JAVA_HOME%\bin;%PATH% && mvn spring-boot:run -Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8"

REM 延迟3秒，确保后端服务启动窗口已打开
timeout /t 3 /nobreak >nul

REM 启动前端服务
echo 启动前端Vue服务...
start "前端服务" cmd /k "cd /d %~dp0\frontend && npm run dev"

echo.
echo =======================================
echo 服务启动成功！
echo =======================================
echo.
echo 服务访问地址：
echo   前端服务: http://localhost:3000
echo   后端服务: http://localhost:8080
echo   Swagger文档: http://localhost:8080/swagger-ui/
echo.
echo 提示：
echo   1. 如需停止服务，请关闭对应的命令窗口
echo   2. 首次启动后端服务可能需要较长时间
echo   3. 确保MySQL数据库已启动并创建了java_manager数据库
echo.
echo 按任意键退出...
pause

REM 启动浏览器（可选）
REM start http://localhost:3000