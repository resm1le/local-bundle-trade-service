package cn.localbundle.trade.api;

import cn.localbundle.trade.api.dto.LockTeamOrderRequestDTO;
import cn.localbundle.trade.api.dto.LockTeamOrderResponseDTO;
import cn.localbundle.trade.api.dto.RefundTeamOrderRequestDTO;
import cn.localbundle.trade.api.dto.RefundTeamOrderResponseDTO;
import cn.localbundle.trade.api.dto.SettleTeamOrderRequestDTO;
import cn.localbundle.trade.api.dto.SettleTeamOrderResponseDTO;
import cn.localbundle.trade.api.response.Response;

public interface IDealTradeService {

    /**
     * 锁定团队订单。
     *
     * @param requestDTO 锁单请求参数
     * @return 锁单结果
     */
    Response<LockTeamOrderResponseDTO> lockTeamOrder(LockTeamOrderRequestDTO requestDTO);

    /**
     * 结算团队订单。
     *
     * @param requestDTO 结算请求参数
     * @return 结算结果
     */
    Response<SettleTeamOrderResponseDTO> settleTeamOrder(SettleTeamOrderRequestDTO requestDTO);

    /**
     * 退款团队订单。
     *
     * @param requestDTO 退款请求参数
     * @return 退款结果
     */
    Response<RefundTeamOrderResponseDTO> refundTeamOrder(RefundTeamOrderRequestDTO requestDTO);
}
