package cn.localbundle.trade.trigger.metrics;

import cn.localbundle.trade.domain.trade.service.ITradeTaskService;
import cn.localbundle.trade.domain.trade.service.stock.ISkuStockService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

@Service
public class TradeMetricsService {

    private final MeterRegistry meterRegistry;
    private final Timer previewDuration;
    private final Counter lockSuccess;
    private final Counter settlementSuccess;
    private final Counter refundSuccess;
    private final Counter skuReserveSuccess;
    private final Counter skuRepairCounter;
    private final Counter skuReconcileCounter;

    public TradeMetricsService(MeterRegistry meterRegistry, ITradeTaskService tradeTaskService, ISkuStockService skuStockService) {
        this.meterRegistry = meterRegistry;
        this.previewDuration = Timer.builder("local.bundle.trade.preview.duration").register(meterRegistry);
        this.lockSuccess = Counter.builder("local.bundle.trade.lock.success").register(meterRegistry);
        this.settlementSuccess = Counter.builder("local.bundle.trade.settlement.success").register(meterRegistry);
        this.refundSuccess = Counter.builder("local.bundle.trade.refund.success").register(meterRegistry);
        this.skuReserveSuccess = Counter.builder("local.bundle.trade.sku.reserve.success").register(meterRegistry);
        this.skuRepairCounter = Counter.builder("local.bundle.trade.sku.repair.count").register(meterRegistry);
        this.skuReconcileCounter = Counter.builder("local.bundle.trade.sku.reconcile.diff.count").register(meterRegistry);
        Gauge.builder("local.bundle.trade.notify.pending", tradeTaskService, service -> service.queryPendingNotifyTaskCount().doubleValue())
                .register(meterRegistry);
        Gauge.builder("local.bundle.trade.sku.repairing.pending", skuStockService, service -> service.queryRepairingReservationCount().doubleValue())
                .register(meterRegistry);
    }

    public Timer.Sample startPreviewTimer() {
        return Timer.start(meterRegistry);
    }

    public void stopPreviewTimer(Timer.Sample sample) {
        if (null != sample) {
            sample.stop(previewDuration);
        }
    }

    public void incrementLockSuccess() {
        lockSuccess.increment();
    }

    public void incrementSettlementSuccess() {
        settlementSuccess.increment();
    }

    public void incrementRefundSuccess() {
        refundSuccess.increment();
    }

    public void incrementSkuReserveSuccess() {
        skuReserveSuccess.increment();
    }

    public void incrementSkuRepair(double amount) {
        skuRepairCounter.increment(amount);
    }

    public void incrementSkuReconcile(double amount) {
        skuReconcileCounter.increment(amount);
    }

}

