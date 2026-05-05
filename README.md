# 本地生活组队套餐交易服务

本项目是一个面向本地生活套餐场景的交易服务，覆盖套餐报价预览、组队锁单、支付结算、成单通知和退款回退等核心流程。
仓库按业务分层组织，保留完整主链路代码与本地运行能力，适合展示交易服务设计、异步通知处理和并发控制实现。

## 业务流程

1. 预览套餐报价
2. 锁定团队订单
3. 完成支付结算
4. 触发成单通知
5. 执行退款回退

## 模块说明

- `local-bundle-trade-app`
  负责应用启动、配置装配和 MyBatis 资源加载。
- `local-bundle-trade-trigger`
  负责 HTTP 接口、消息监听和定时任务入口。
- `local-bundle-trade-domain`
  负责报价、锁单、结算、退款等核心业务逻辑。
- `local-bundle-trade-infrastructure`
  负责 DAO、Repository、Redis、MQ 和通知网关适配。
- `local-bundle-trade-api`
  负责接口定义和 DTO。
- `local-bundle-trade-types`
  负责公共枚举、异常和响应码定义。

## 核心接口

- `POST /api/v1/deal/index/preview_package_quote`
- `POST /api/v1/deal/trade/lock_team_order`
- `POST /api/v1/deal/trade/settle_team_order`
- `POST /api/v1/deal/trade/refund_team_order`
- `GET /api/v1/deal/task/query_notify_task_list`
- `POST /api/v1/deal/task/retry_notify_task`

## 本地运行

本地默认依赖如下：

- Java 8
- MySQL `127.0.0.1:13306`
- Redis `127.0.0.1:16379`
- RabbitMQ `127.0.0.1:5672`
- 应用端口 `18091`

建议按以下顺序启动：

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

健康检查地址：

```text
http://127.0.0.1:18091/actuator/health
```

更多本地环境说明见 [`docs/ops/local-environment.md`](D:/developing/local-bundle-trade-service/docs/ops/local-environment.md)。

