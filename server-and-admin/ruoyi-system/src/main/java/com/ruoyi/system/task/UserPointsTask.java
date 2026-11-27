package com.ruoyi.quartz.task;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.domain.MonthlyPointsRule;
import com.ruoyi.system.domain.UserPoints;
import com.ruoyi.system.domain.UserPointsRecord;
import com.ruoyi.system.mapper.MonthlyPointsRuleMapper;
import com.ruoyi.system.mapper.UserPointsMapper;
import com.ruoyi.system.mapper.UserPointsRecordMapper;

/**
 * 用户积分定时任务
 */
@Component("userPointsTask")
public class UserPointsTask
{
    @Autowired
    private UserPointsMapper userPointsMapper;

    @Autowired
    private MonthlyPointsRuleMapper monthlyPointsRuleMapper;

    @Autowired
    private UserPointsRecordMapper userPointsRecordMapper;

    /**
     * 默认每日发放积分
     * 不传参数时，默认给 userId=1 发 10 积分
     */
    public void dailyAddPoints()
    {
        dailyAddPoints(1L, "测试用户", 10);
    }

    /**
     * 每日给指定用户发放积分
     *
     * @param userId 用户ID
     * @param userName 用户姓名
     * @param addPointsNum 发放积分数量
     */
    public void dailyAddPoints(Long userId, String userName, Integer addPointsNum)
    {
        if (userId == null || addPointsNum == null)
        {
            return;
        }

        BigDecimal addPoints = new BigDecimal(addPointsNum.toString());

        addPointsToUser(
                userId,
                userName,
                addPoints,
                "每日积分发放",
                "定时任务自动发放积分：" + addPoints,
                "daily"
        );
    }

    /**
     * 后台单独发放积分
     *
     * 这个方法给后台定时任务的“执行一次”使用
     *
     * @param userId 用户ID
     * @param userName 用户姓名
     * @param addPointsNum 发放积分数量
     */
    public void manualAddPoints(Long userId, String userName, Integer addPointsNum)
    {
        if (userId == null || addPointsNum == null)
        {
            return;
        }

        BigDecimal addPoints = new BigDecimal(addPointsNum.toString());

        addPointsToUser(
                userId,
                userName,
                addPoints,
                "后台单独发放积分",
                "后台手动发放积分：" + addPoints,
                "manual"
        );
    }

    /**
     * 每月按名单发放积分
     *
     * 这个方法会读取 monthly_points_rule 表：
     * status = 0 的记录会参与发放
     * status = 1 的记录不会发放
     */
    public void monthlyGivePoints()
    {
        MonthlyPointsRule query = new MonthlyPointsRule();

        // 若依 sys_normal_disable 字典一般是：0正常，1停用
        query.setStatus("0");

        List<MonthlyPointsRule> ruleList = monthlyPointsRuleMapper.selectMonthlyPointsRuleList(query);

        if (ruleList == null || ruleList.size() == 0)
        {
            return;
        }

        for (MonthlyPointsRule rule : ruleList)
        {
            if (rule == null)
            {
                continue;
            }

            Long userId = rule.getUserId();
            String userName = rule.getUserName();
            BigDecimal addPoints = rule.getPoints();

            if (userId == null || addPoints == null)
            {
                continue;
            }

            if (addPoints.compareTo(BigDecimal.ZERO) <= 0)
            {
                continue;
            }

            addPointsToUser(
                    userId,
                    userName,
                    addPoints,
                    "每月积分发放",
                    "每月自动发放积分：" + addPoints,
                    "monthly"
            );
        }
    }

    /**
     * 给用户增加积分的公共方法
     *
     * @param userId 用户ID
     * @param userName 用户姓名
     * @param addPoints 增加积分
     * @param sourceDesc 积分明细显示名称
     * @param remark 备注
     * @param sourceType 来源类型：daily / monthly / manual
     */
    private void addPointsToUser(Long userId, String userName, BigDecimal addPoints,
                                 String sourceDesc, String remark, String sourceType)
    {
        if (userId == null || addPoints == null)
        {
            return;
        }

        UserPoints query = new UserPoints();
        query.setUserId(userId);

        List<UserPoints> list = userPointsMapper.selectUserPointsList(query);

        // 如果用户积分记录不存在，则新增一条
        if (list == null || list.size() == 0)
        {
            UserPoints userPoints = new UserPoints();
            userPoints.setUserId(userId);
            userPoints.setUserName(userName);
            userPoints.setPoints(addPoints);
            userPoints.setCreateTime(DateUtils.getNowDate());
            userPoints.setRemark(remark);

            userPointsMapper.insertUserPoints(userPoints);

            // 新增积分明细记录
            insertAddPointsRecord(
                    userId,
                    userName,
                    addPoints,
                    BigDecimal.ZERO,
                    addPoints,
                    sourceType,
                    sourceDesc,
                    remark
            );

            return;
        }

        UserPoints userPoints = list.get(0);

        BigDecimal currentPoints = userPoints.getPoints();
        if (currentPoints == null)
        {
            currentPoints = BigDecimal.ZERO;
        }

        BigDecimal afterPoints = currentPoints.add(addPoints);

        userPoints.setPoints(afterPoints);

        if (userPoints.getUserName() == null || "".equals(userPoints.getUserName()))
        {
            userPoints.setUserName(userName);
        }

        userPoints.setUpdateTime(DateUtils.getNowDate());
        userPoints.setRemark(remark);

        userPointsMapper.updateUserPoints(userPoints);

        // 新增积分明细记录
        insertAddPointsRecord(
                userId,
                userPoints.getUserName(),
                addPoints,
                currentPoints,
                afterPoints,
                sourceType,
                sourceDesc,
                remark
        );
    }

    /**
     * 新增积分增加明细
     */
    private void insertAddPointsRecord(Long userId, String userName, BigDecimal addPoints,
                                       BigDecimal beforePoints, BigDecimal afterPoints,
                                       String sourceType, String sourceDesc, String remark)
    {
        UserPointsRecord record = new UserPointsRecord();

        record.setUserId(userId);
        record.setUserName(userName);
        record.setChangeType("add");
        record.setChangePoints(addPoints);
        record.setBeforePoints(beforePoints);
        record.setAfterPoints(afterPoints);

        record.setSourceType(sourceType);
        record.setSourceDesc(sourceDesc);

        record.setCreateTime(DateUtils.getNowDate());
        record.setRemark(remark);

        userPointsRecordMapper.insertUserPointsRecord(record);
    }
}