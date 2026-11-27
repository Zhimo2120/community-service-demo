package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.MonthlyPointsRule;

/**
 * 按时积分发放Service接口
 * 
 * @author ruoyi
 * @date 2026-05-14
 */
public interface IMonthlyPointsRuleService 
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
     * 批量删除按时积分发放
     * 
     * @param ruleIds 需要删除的按时积分发放主键集合
     * @return 结果
     */
    public int deleteMonthlyPointsRuleByRuleIds(Long[] ruleIds);

    /**
     * 删除按时积分发放信息
     * 
     * @param ruleId 按时积分发放主键
     * @return 结果
     */
    public int deleteMonthlyPointsRuleByRuleId(Long ruleId);
}
