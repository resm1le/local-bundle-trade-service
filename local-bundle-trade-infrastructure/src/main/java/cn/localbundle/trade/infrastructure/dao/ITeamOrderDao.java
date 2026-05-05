package cn.localbundle.trade.infrastructure.dao;

import cn.localbundle.trade.infrastructure.dao.po.TeamOrderPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface ITeamOrderDao {

    void insert(TeamOrderPO teamOrder);

    int updateAddLockCount(String teamId);

    int updateSubtractionLockCount(String teamId);

    TeamOrderPO queryTeamProgress(String teamId);

    TeamOrderPO queryTeamOrderByTeamId(String teamId);

    List<TeamOrderPO> queryTeamOrdersByTeamIds(@Param("teamIds") Set<String> teamIds);

    int updateAddCompleteCount(String teamId);

    int updateOrderStatusToComplete(String teamId);

    List<TeamOrderPO> queryAvailableTeamOrdersByTeamIds(@Param("teamIds") Set<String> teamIds);

    Integer queryAllTeamCount(@Param("teamIds") Set<String> teamIds);

    Integer queryAllTeamCompleteCount(@Param("teamIds") Set<String> teamIds);

    Integer queryAllUserCount(@Param("teamIds") Set<String> teamIds);

    int unpaid2Refund(TeamOrderPO teamOrderReq);

    int paid2Refund(TeamOrderPO teamOrderReq);

    int paidTeam2Refund(TeamOrderPO teamOrderReq);

    int paidTeam2RefundFail(TeamOrderPO teamOrderReq);

}
