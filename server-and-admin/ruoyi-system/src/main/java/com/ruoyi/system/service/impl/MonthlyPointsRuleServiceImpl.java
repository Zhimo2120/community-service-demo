package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.MonthlyPointsRuleMapper;
import com.ruoyi.system.domain.MonthlyPointsRule;
import com.ruoyi.system.service.IMonthlyPointsRuleService;

/**
 * 按时积分发放Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-05-14
 */
@Service
public class MonthlyPointsRuleServiceImpl implements IMonthlyPointsRuleService 
{
    @Autowired
    private MonthlyPointsRuleMapper monthlyPointsRuleMapper;

    /**
     * 查询按时积分发放
     * 
     * @param ruleId 按时积分发放主键
     * @return 按时积分发放
     */
    @Override
    public MonthlyPointsRule selectMonthlyPointsRuleByRuleId(Long ruleId)
    {
        return monthlyPointsRuleMapper.selectMonthlyPointsRuleByRuleId(ruleId);
    }

    /**
     * 查询按时积分发放列表
     * 
     * @param monthlyPointsRule 按时积分发放
     * @return 按时积分发放
     */
    @Override
    public List<MonthlyPointsRule> selectMonthlyPointsRuleList(MonthlyPointsRule monthlyPointsRule)
    {
        return monthlyPointsRuleMapper.selectMonthlyPointsRuleList(monthlyPointsRule);
    }

    /**
     * 新增按时积分发放
     * 
     * @param monthlyPointsRule 按时积分发放
     * @return 结果
     */
    @Override
    public int insertMonthlyPointsRule(MonthlyPointsRule monthlyPointsRule)
    {
        monthlyPointsRule.setCreateTime(DateUtils.getNowDate());
        return monthlyPointsRuleMapper.insertMonthlyPointsRule(monthlyPointsRule);
    }

    /**
     * 修改按时积分发放
     * 
     * @param monthlyPointsRule 按时积分发放
     * @return 结果
     */
    @Override
    public int updateMonthlyPointsRule(MonthlyPointsRule monthlyPointsRule)
    {
        monthlyPointsRule.setUpdateTime(DateUtils.getNowDate());
        return monthlyPointsRuleMapper.updateMonthlyPointsRule(monthlyPointsRule);
    }

    /**
     * 批量删除按时积分发放
     * 
     * @param ruleIds 需要删除的按时积分发放主键
     * @return 结果
     */
    @Override
    public int deleteMonthlyPointsRuleByRuleIds(Long[] ruleIds)
    {
        return monthlyPointsRuleMapper.deleteMonthlyPointsRuleByRuleIds(ruleIds);
    }

    /**
     * 删除按时积分发放信息
     * 
     * @param ruleId 按时积分发放主键
     * @return 结果
     */
    @Override
    public int deleteMonthlyPointsRuleByRuleId(Long ruleId)
    {
        return monthlyPointsRuleMapper.deleteMonthlyPointsRuleByRuleId(ruleId);
    }
}
