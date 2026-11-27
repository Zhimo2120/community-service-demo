package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.MonthlyPointsRule;

/**
 * 按时积分发放Mapper接口
 * 
 * @author ruoyi
 * @date 2026-05-14
 */
public interface MonthlyPointsRuleMapper 
{
    /**
     * 查询按时积分发放
     * 
     * @param ruleId 按时积分发放主键
     * @return 按时积分发放
     */
    public MonthlyPointsRule selectMonthlyPointsRuleByRuleId(Long ruleId);

    /**
     * 查询按时积分发放列表
     * 
     * @param monthlyPointsRule 按时积分发放
     * @return 按时积分发放集合
     */
    public List<MonthlyPointsRule> selectMonthlyPointsRuleList(MonthlyPointsRule monthlyPointsRule);

    /**
     * 新增按时积分发放
     * 
     * @param monthlyPointsRule 按时积分发放
     * @return 结果
     */
    public int insertMonthlyPointsRule(MonthlyPointsRule monthlyPointsRule);

    /**
     * 修改按时积分发放
     * 
     * @param monthlyPointsRule 按时积分发放
     * @return 结果
     */
    public int updateMonthlyPointsRule(MonthlyPointsRule monthlyPointsRule);

    /**
     * 删除按时积分发放
     * 
     * @param ruleId 按时积分发放主键
     * @return 结果
     */
    public int deleteMonthlyPointsRuleByRuleId(Long ruleId);

    /**
     * 批量删除按时积分发放
     * 
     * @param ruleIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteMonthlyPointsRuleByRuleIds(Long[] ruleIds);
}
