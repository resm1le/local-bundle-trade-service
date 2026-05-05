# 本地环境说明

## 运行基线

本地默认按以下依赖运行：

- Java 8
- MySQL `127.0.0.1:13306`
- Redis `127.0.0.1:16379`
- RabbitMQ `127.0.0.1:5672`
- 应用端口 `18091`
- 默认数据库名 `local_bundle_trade`

## 启动步骤

1. 启动本地 Docker 中间件

```powershell
docker compose -f .\docs\ops\docker-compose.local.yml up -d
```

2. 初始化本地数据库

```powershell
mysql -h 127.0.0.1 -P 13306 -u root -proot local_bundle_trade < .\docs\ops\local-schema.sql
```

3. 启动应用

```powershell
.\scripts\start-local.ps1
```

4. 执行主链路验证

```powershell
.\scripts\verify-local-flow.ps1
```

## 常用地址

- 健康检查：`http://127.0.0.1:18091/actuator/health`
- 指标接口：`http://127.0.0.1:18091/actuator/prometheus`

## 常见检查项

- Java 8 路径默认是 `D:\java\jdk8\bin\java.exe`，如本机路径不同，需要先调整 [`scripts/start-local.ps1`](D:/developing/local-bundle-trade-service/scripts/start-local.ps1)。
- 运行前确认 Docker 容器已启动，MySQL、Redis、RabbitMQ 端口分别可访问 `13306`、`16379`、`5672`。
- 如果 `local-bundle-trade-app.jar` 不存在，需要先构建应用，或确保 `mvn` 可用以便启动脚本自动构建。
- 如果健康检查长时间未就绪，请优先查看标准输出日志 `logs/local-app.out.log` 和标准错误日志 `logs/local-app.err.log`。

## 相关文件

- 本地中间件编排：`docs/ops/docker-compose.local.yml`
- 本地初始化 SQL：`docs/ops/local-schema.sql`
- 应用启动脚本：`scripts/start-local.ps1`
- 主链路验证脚本：`scripts/verify-local-flow.ps1`

