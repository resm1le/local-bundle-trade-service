package cn.localbundle.trade.trigger.http;

import cn.localbundle.trade.api.IDealIndexService;
import cn.localbundle.trade.api.dto.PackageQuoteRequestDTO;
import cn.localbundle.trade.api.dto.PackageQuoteResponseDTO;
import cn.localbundle.trade.api.response.Response;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteRequestEntity;
import cn.localbundle.trade.domain.activity.model.entity.PackageQuoteEntity;
import cn.localbundle.trade.domain.activity.model.entity.UserTeamOrderDetailEntity;
import cn.localbundle.trade.domain.activity.model.valobj.PackagePlanDiscountVO;
import cn.localbundle.trade.domain.activity.model.valobj.TeamStatisticVO;
import cn.localbundle.trade.domain.activity.service.IPackageQuoteDomainService;
import cn.localbundle.trade.trigger.metrics.TradeMetricsService;
import cn.localbundle.trade.trigger.rate.LocalRateLimit;
import cn.localbundle.trade.types.enums.ResponseCode;
import com.alibaba.fastjson.JSON;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@RestController
@CrossOrigin("*")
@RequestMapping(DealIndexController.DEAL_PREFIX)
public class DealIndexController implements IDealIndexService {

    public static final String DEAL_PREFIX = "/api/v1/deal/index/";
    private static final String DEAL_PREVIEW_PATH = "preview_package_quote";

    @Resource
    private IPackageQuoteDomainService packageQuoteDomainService;
    @Resource
    private TradeMetricsService tradeMetricsService;

    @LocalRateLimit(key = "userId", fallbackMethod = "previewPackageQuoteFallback", permitsPerSecond = 1.0d, blacklistCount = 1)
    @RequestMapping(value = DEAL_PREVIEW_PATH, method = RequestMethod.POST)
    @Override
    public Response<PackageQuoteResponseDTO> previewPackageQuote(@RequestBody PackageQuoteRequestDTO requestDTO) {
        Timer.Sample sample = tradeMetricsService.startPreviewTimer();
        try {
            log.info("preview package quote start userId:{} goodsId:{}", requestDTO.getUserId(), requestDTO.getGoodsId());

            if (StringUtils.isBlank(requestDTO.getUserId()) || StringUtils.isBlank(requestDTO.getSource()) || StringUtils.isBlank(requestDTO.getChannel()) || StringUtils.isBlank(requestDTO.getGoodsId())) {
                return Response.<PackageQuoteResponseDTO>builder()
                        .code(ResponseCode.ILLEGAL_PARAMETER.getCode())
                        .info(ResponseCode.ILLEGAL_PARAMETER.getInfo())
                        .build();
            }

            PackageQuoteEntity trialBalanceEntity = packageQuoteDomainService.previewQuote(PackageQuoteRequestEntity.builder()
                    .userId(requestDTO.getUserId())
                    .source(requestDTO.getSource())
                    .channel(requestDTO.getChannel())
                    .goodsId(requestDTO.getGoodsId())
                    .build());

            PackagePlanDiscountVO packagePlanDiscountVO = trialBalanceEntity.getPackagePlanDiscountVO();
            Long activityId = packagePlanDiscountVO.getActivityId();

            List<UserTeamOrderDetailEntity> userTeamOrderDetailEntities = packageQuoteDomainService.queryInProgressTeamOrderDetailList(activityId, requestDTO.getUserId(), 1, 2);
            TeamStatisticVO teamStatisticVO = packageQuoteDomainService.queryTeamStatisticByActivityId(activityId);

            PackageQuoteResponseDTO.Goods goods = PackageQuoteResponseDTO.Goods.builder()
                    .goodsId(trialBalanceEntity.getGoodsId())
                    .originalPrice(trialBalanceEntity.getOriginalPrice())
                    .deductionPrice(trialBalanceEntity.getDeductionPrice())
                    .payPrice(trialBalanceEntity.getPayPrice())
                    .build();

            List<PackageQuoteResponseDTO.Team> teams = new ArrayList<>();
            if (null != userTeamOrderDetailEntities && !userTeamOrderDetailEntities.isEmpty()) {
                for (UserTeamOrderDetailEntity userTeamOrderDetailEntity : userTeamOrderDetailEntities) {
                    PackageQuoteResponseDTO.Team team = PackageQuoteResponseDTO.Team.builder()
                            .userId(userTeamOrderDetailEntity.getUserId())
                            .teamId(userTeamOrderDetailEntity.getTeamId())
                            .activityId(userTeamOrderDetailEntity.getActivityId())
                            .targetCount(userTeamOrderDetailEntity.getTargetCount())
                            .completeCount(userTeamOrderDetailEntity.getCompleteCount())
                            .lockCount(userTeamOrderDetailEntity.getLockCount())
                            .validStartTime(userTeamOrderDetailEntity.getValidStartTime())
                            .validEndTime(userTeamOrderDetailEntity.getValidEndTime())
                            .validTimeCountdown(PackageQuoteResponseDTO.Team.differenceDateTime2Str(new Date(), userTeamOrderDetailEntity.getValidEndTime()))
                            .outTradeNo(userTeamOrderDetailEntity.getOutTradeNo())
                            .build();
                    teams.add(team);
                }
            }

            PackageQuoteResponseDTO.TeamStatistic teamStatistic = PackageQuoteResponseDTO.TeamStatistic.builder()
                    .allTeamCount(teamStatisticVO.getAllTeamCount())
                    .allTeamCompleteCount(teamStatisticVO.getAllTeamCompleteCount())
                    .allTeamUserCount(teamStatisticVO.getAllTeamUserCount())
                    .build();

            Response<PackageQuoteResponseDTO> response = Response.<PackageQuoteResponseDTO>builder()
                    .code(ResponseCode.SUCCESS.getCode())
                    .info(ResponseCode.SUCCESS.getInfo())
                    .data(PackageQuoteResponseDTO.builder()
                            .activityId(activityId)
                            .goods(goods)
                            .teamList(teams)
                            .teamStatistic(teamStatistic)
                            .build())
                    .build();

            log.info("preview package quote success userId:{} goodsId:{} response:{}", requestDTO.getUserId(), requestDTO.getGoodsId(), JSON.toJSONString(response));
            return response;
        } catch (Exception e) {
            log.error("preview package quote error userId:{} goodsId:{}", requestDTO.getUserId(), requestDTO.getGoodsId(), e);
            return Response.<PackageQuoteResponseDTO>builder()
                    .code(ResponseCode.UN_ERROR.getCode())
                    .info(ResponseCode.UN_ERROR.getInfo())
                    .build();
        } finally {
            tradeMetricsService.stopPreviewTimer(sample);
        }
    }

    public Response<PackageQuoteResponseDTO> previewPackageQuoteFallback(@RequestBody PackageQuoteRequestDTO requestDTO) {
        log.error("preview package quote rate limited userId:{}", requestDTO.getUserId());
        return Response.<PackageQuoteResponseDTO>builder()
                .code(ResponseCode.RATE_LIMITER.getCode())
                .info(ResponseCode.RATE_LIMITER.getInfo())
                .build();
    }

}



