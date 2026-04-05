# Spring Cloud Alibaba Demo 启动脚本
# 使用说明：在 PowerShell 中运行 .\startup.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Spring Cloud Alibaba Demo 启动脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Java 环境
Write-Host "检查 Java 环境..." -ForegroundColor Yellow
$javaVersion = java -version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "错误：未找到 Java 环境，请先安装 JDK 17+" -ForegroundColor Red
    exit 1
}
Write-Host "Java 环境正常" -ForegroundColor Green
Write-Host ""

# 步骤1：编译项目
Write-Host "步骤1: 编译项目..." -ForegroundColor Yellow
mvn clean install -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Host "编译失败，请检查代码" -ForegroundColor Red
    exit 1
}
Write-Host "编译成功" -ForegroundColor Green
Write-Host ""

# 步骤2：启动 Nacos（如果本地没有，需要手动下载启动）
Write-Host "步骤2: 检查 Nacos..." -ForegroundColor Yellow
Write-Host "请确保 Nacos 已启动在 http://127.0.0.1:8848" -ForegroundColor Cyan
Write-Host "如果未启动，请：" -ForegroundColor Cyan
Write-Host "  1. 下载 Nacos: https://github.com/alibaba/nacos/releases" -ForegroundColor Cyan
Write-Host "  2. 解压后运行: startup.cmd -m standalone" -ForegroundColor Cyan
Write-Host ""
Read-Host "按 Enter 键继续（确保Nacos已启动）"

# 步骤3：启动 User Service
Write-Host "步骤3: 启动 User Service..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-Command", "cd '$PSScriptRoot\user-service'; mvn spring-boot:run" -WindowStyle Normal
Write-Host "User Service 启动中... 端口: 8081" -ForegroundColor Green
Start-Sleep -Seconds 5

# 步骤4：启动 Order Service
Write-Host "步骤4: 启动 Order Service..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-Command", "cd '$PSScriptRoot\order-service'; mvn spring-boot:run" -WindowStyle Normal
Write-Host "Order Service 启动中... 端口: 8082" -ForegroundColor Green
Start-Sleep -Seconds 5

# 步骤5：启动 Gateway
Write-Host "步骤5: 启动 Gateway..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-Command", "cd '$PSScriptRoot\gateway-service'; mvn spring-boot:run" -WindowStyle Normal
Write-Host "Gateway 启动中... 端口: 8080" -ForegroundColor Green
Start-Sleep -Seconds 3

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "所有服务启动完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "访问地址：" -ForegroundColor Cyan
Write-Host "  - 网关入口: http://localhost:8080" -ForegroundColor White
Write-Host "  - Nacos控制台: http://localhost:8848/nacos (默认账号密码: nacos/nacos)" -ForegroundColor White
Write-Host ""
Write-Host "测试接口：" -ForegroundColor Cyan
Write-Host "  - 用户服务: http://localhost:8080/api/user/list" -ForegroundColor White
Write-Host "  - 订单服务: http://localhost:8080/api/order/list" -ForegroundColor White
Write-Host "  - 测试Feign: http://localhost:8080/api/order/test-feign" -ForegroundColor White
Write-Host ""
Write-Host "按任意键退出此窗口（服务会继续在后台运行）" -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
