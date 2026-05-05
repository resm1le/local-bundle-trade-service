package cn.localbundle.trade.trigger.http;

import cn.localbundle.trade.api.IDealTradeService;
import cn.localbundle.trade.api.dto.LockTeamOrderRequestDTO;
import cn.localbundle.trade.api.dto.LockTeamOrderResponseDTO;
import cn.localbundle.trade.api.dto.RefundTeamOrderRequestDTO;
import cn.localbundle.trade.api.dto.RefundTeamOrderResponseDTO;
import cn.localbundle.trade.api.dto.SettleTeamOrderRequestDTO;
import cn.localbundle.trade.api.dto.SettleTeamOrderResponseDTO;
import cn.localbundle.trade.api.response.Response;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteRequestEntity;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteEntity;
import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.service.IPackageQuoteDomainService;
import cn.localbundle.trade.domain.trade.model.entity.TradeOrderEntity;
import cn.localbundle.trade.domain.trade.model.entity.PayActivityEntity;
import cn.localbundle.trade.domain.trade.model.entity.PayDiscountEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradePaySettlementEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradePaySuccessEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundBehaviorEntity;
import cn.localbundle.trade.domain.trade.model.entity.TradeRefundCommandEntity;
import cn.localbundle.trade.domain.trade.model.entity.UserEntity;
import cn.localbundle.trade.domain.trade.model.valobj.TeamProgressVO;
import cn.localbundle.trade.domain.trade.model.valobj.NotifyConfigVO;
import cn.localbundle.trade.domain.trade.model.valobj.NotifyTypeEnumVO;
import cn.localbundle.trade.domain.trade.model.valobj.TradeOrderStatusEnumVO;
import cn.localbundle.trade.domain.trade.service.ITradeLockOrderService;
import cn.localbundle.trade.domain.trade.service.ITradeRefundOrderService;
import cn.localbundle.trade.domain.trade.service.ITradeSettlementOrderService;
import cn.localbundle.trade.trigger.metrics.TradeMetricsService;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Objects;

@Slf4j
@RestController
@CrossOrigin("*")
@RequestMapping(DealTradeController.DEAL_PREFIX)
public class DealTradeController implements IDealTradeService {

    public static final String DEAL_PREFIX = "/api/v1/deal/trade/";

    @Resource
    private IPackageQuoteDomainService packageQuoteDomainService;
    @Resource
    private ITradeLockOrderService tradeOrderService;
    @Resource
    private ITradeSettlementOrderService tradeSettlementOrderService;
    @Resource
    private ITradeRefundOrderService tradeRefundOrderService;
    @Resource
    private TradeMetricsService tradeMetricsService;

    @RequestMapping(value = "lock_team_order", method = RequestMethod.POST)
    @Override
    public Response<LockTeamOrderResponseDTO> lockTeamOrder(@Valid @RequestBody LockTeamOrderRequestDTO requestDTO) {
        try {
            String userId = requestDTO.getUserId();
            String source = requestDTO.getSource();
            String channel = requestDTO.getChannel();
            String goodsId = requestDTO.getGoodsId();
            Long activityId = requestDTO.getActivityId();
            String outTradeNo = requestDTO.getOutTradeNo();
            String teamId = requestDTO.getTeamId();
            LockTeamOrderRequestDTO.NotifyConfigVO notifyConfigVO = normalizeNotifyConfig(requestDTO.getNotifyConfigVO());

            log.info("trade lock start userId:{} request:{}", userId, JSON.toJSONString(requestDTO));

            if (NotifyTypeEnumVO.HTTP.name().equalsIgnoreCase(notifyConfigVO.getNotifyType()) && StringUtils.isBlank(notifyConfigVO.getNotifyUrl())) {
                throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "notifyUrl must not be blank");
            }

            TradeOrderEntity pendingTradeOrder = tradeOrderService.queryPendingTradeOrderByOutTradeNo(userId, outTradeNo);
            if (null != pendingTradeOrder && TradeOrderStatusEnumVO.CREATE.equals(pendingTradeOrder.getTradeOrderStatusEnumVO())) {
                tradeMetricsService.incrementLockSuccess();
                return Response.<LockTeamOrderResponseDTO>builder()
                        .code(ResponseCode.SUCCESS.getCode())
                        .info(ResponseCode.SUCCESS.getInfo())
                        .data(LockTeamOrderResponseDTO.builder()
                                .orderId(pendingTradeOrder.getOrderId())
                                .originalPrice(pendingTradeOrder.getOriginalPrice())
                                .deductionPrice(pendingTradeOrder.getDeductionPrice())
                                .payPrice(pendingTradeOrder.getPayPrice())
                                .tradeOrderStatus(pendingTradeOrder.getTradeOrderStatusEnumVO().getCode())
                                .teamId(pendingTradeOrder.getTeamId())
                                .build())
                        .build();
            }

            if (StringUtils.isNotBlank(teamId)) {
                TeamProgressVO teamProgressVO = tradeOrderService.queryTeamProgress(teamId);
                if (null != teamProgressVO && Objects.equals(teamProgressVO.getTargetCount(), teamProgressVO.getLockCount())) {
                    return Response.<LockTeamOrderResponseDTO>builder()
                            .code(ResponseCode.E0006.getCode())
                            .info(ResponseCode.E0006.getInfo())
                            .build();
                }
            }

            PackageQuoteEntity trialBalanceEntity = packageQuoteDomainService.previewQuote(PackageQuoteRequestEntity.builder()
                    .userId(userId)
                    .source(source)
                    .channel(channel)
                    .goodsId(goodsId)
                    .activityId(activityId)
                    .build());

            if (!trialBalanceEntity.getIsVisible() || !trialBalanceEntity.getIsEnable()) {
                return Response.<LockTeamOrderResponseDTO>builder()
                        .code(ResponseCode.E0007.getCode())
                        .info(ResponseCode.E0007.getInfo())
                        .build();
            }

            PackagePlanDiscountVO packagePlanDiscountVO = trialBalanceEntity.getPackagePlanDiscountVO();

            TradeOrderEntity lockedTradeOrder = tradeOrderService.lockTeamOrder(
                    UserEntity.builder().userId(userId).build(),
                    PayActivityEntity.builder()
                            .teamId(teamId)
                            .activityId(activityId)
                            .activityName(packagePlanDiscountVO.getActivityName())
                            .startTime(packagePlanDiscountVO.getStartTime())
                            .endTime(packagePlanDiscountVO.getEndTime())
                            .validTime(packagePlanDiscountVO.getValidTime())
                            .targetCount(packagePlanDiscountVO.getTarget())
                            .build(),
                    PayDiscountEntity.builder()
                            .source(source)
                            .channel(channel)
                            .goodsId(goodsId)
                            .goodsName(trialBalanceEntity.getGoodsName())
                            .originalPrice(trialBalanceEntity.getOriginalPrice())
                            .deductionPrice(trialBalanceEntity.getDeductionPrice())
                            .payPrice(trialBalanceEntity.getPayPrice())
                            .outTradeNo(outTradeNo)
                            .notifyConfigVO(NotifyConfigVO.builder()
                                    .notifyType(resolveNotifyType(notifyConfigVO))
                                    .notifyMQ(notifyConfigVO.getNotifyMQ())
                                    .notifyUrl(notifyConfigVO.getNotifyUrl())
                            .build())
                    .build());

            tradeMetricsService.incrementLockSuccess();
            tradeMetricsService.incrementSkuReserveSuccess();
            log.info("trade lock success userId:{} response:{}", userId, JSON.toJSONString(lockedTradeOrder));

            return Response.<LockTeamOrderResponseDTO>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(LockTeamOrderResponseDTO.builder()
                            .orderId(lockedTradeOrder.getOrderId())
                            .originalPrice(lockedTradeOrder.getOriginalPrice())
                            .deductionPrice(lockedTradeOrder.getDeductionPrice())
                            .payPrice(lockedTradeOrder.getPayPrice())
                            .tradeOrderStatus(lockedTradeOrder.getTradeOrderStatusEnumVO().getCode())
                            .teamId(lockedTradeOrder.getTeamId())
                            .build())
                    .build();
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ResponseCode.UN_ERROR.getCode(), e.getMessage());
        }
    }

    @RequestMapping(value = "settle_team_order", method = RequestMethod.POST)
    @Override
    public Response<SettleTeamOrderResponseDTO> settleTeamOrder(@Valid @RequestBody SettleTeamOrderRequestDTO requestDTO) {
        log.info("trade settlement start userId:{} outTradeNo:{}", requestDTO.getUserId(), requestDTO.getOutTradeNo());

        try {
            TradePaySettlementEntity tradePaySettlementEntity = tradeSettlementOrderService.settleTeamOrder(TradePaySuccessEntity.builder()
                    .source(requestDTO.getSource())
                    .channel(requestDTO.getChannel())
                    .userId(requestDTO.getUserId())
                    .outTradeNo(requestDTO.getOutTradeNo())
                    .outTradeTime(requestDTO.getOutTradeTime())
                    .build());

            Response<SettleTeamOrderResponseDTO> response = Response.<SettleTeamOrderResponseDTO>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(SettleTeamOrderResponseDTO.builder()
                            .userId(tradePaySettlementEntity.getUserId())
                            .teamId(tradePaySettlementEntity.getTeamId())
                            .activityId(tradePaySettlementEntity.getActivityId())
                            .outTradeNo(tradePaySettlementEntity.getOutTradeNo())
                            .build())
                    .build();

            tradeMetricsService.incrementSettlementSuccess();
            log.info("trade settlement success userId:{} outTradeNo:{} response:{}", requestDTO.getUserId(), requestDTO.getOutTradeNo(), JSON.toJSONString(response));
            return response;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ResponseCode.UN_ERROR.getCode(), e.getMessage());
        }
    }

    @RequestMapping(value = "refund_team_order", method = RequestMethod.POST)
    @Override
    public Response<RefundTeamOrderResponseDTO> refundTeamOrder(@Valid @RequestBody RefundTeamOrderRequestDTO requestDTO) {
        log.info("trade refund start userId:{} outTradeNo:{}", requestDTO.getUserId(), requestDTO.getOutTradeNo());

        try {
            TradeRefundBehaviorEntity tradeRefundBehaviorEntity = tradeRefundOrderService.refundOrder(TradeRefundCommandEntity.builder()
                    .userId(requestDTO.getUserId())
                    .outTradeNo(requestDTO.getOutTradeNo())
                    .source(requestDTO.getSource())
                    .channel(requestDTO.getChannel())
                    .build());

            Response<RefundTeamOrderResponseDTO> response = Response.<RefundTeamOrderResponseDTO>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(RefundTeamOrderResponseDTO.builder()
                            .userId(tradeRefundBehaviorEntity.getUserId())
                            .orderId(tradeRefundBehaviorEntity.getOrderId())
                            .teamId(tradeRefundBehaviorEntity.getTeamId())
                            .code(tradeRefundBehaviorEntity.getTradeRefundBehaviorEnum().getCode())
                            .info(tradeRefundBehaviorEntity.getTradeRefundBehaviorEnum().getInfo())
                            .build())
                    .build();

            tradeMetricsService.incrementRefundSuccess();
            log.info("trade refund success userId:{} outTradeNo:{} response:{}", requestDTO.getUserId(), requestDTO.getOutTradeNo(), JSON.toJSONString(response));
            return response;
        } catch (AppException e) {
            throw e;
        } catch (Exception e) {
            throw new AppException(ResponseCode.UN_ERROR.getCode(), e.getMessage());
        }
    }

    private LockTeamOrderRequestDTO.NotifyConfigVO normalizeNotifyConfig(LockTeamOrderRequestDTO.NotifyConfigVO notifyConfigVO) {
        if (notifyConfigVO == null || StringUtils.isBlank(notifyConfigVO.getNotifyType())) {
            LockTeamOrderRequestDTO.NotifyConfigVO defaultConfig = new LockTeamOrderRequestDTO.NotifyConfigVO();
            defaultConfig.setNotifyType(NotifyTypeEnumVO.MQ.name());
            return defaultConfig;
        }
        return notifyConfigVO;
    }

    private NotifyTypeEnumVO resolveNotifyType(LockTeamOrderRequestDTO.NotifyConfigVO notifyConfigVO) {
        try {
            return NotifyTypeEnumVO.valueOf(notifyConfigVO.getNotifyType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(), "notifyType only supports HTTP or MQ");
        }
    }

}




