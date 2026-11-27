package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.UserPointsMapper;
import com.ruoyi.system.domain.UserPoints;
import com.ruoyi.system.service.IUserPointsService;

/**
 * 用户积分Service业务层处理
 * 
 * @author zhimo
 * @date 2026-05-11
 */
@Service
public class UserPointsServiceImpl implements IUserPointsService 
{
    @Autowired
    private UserPointsMapper userPointsMapper;

    /**
     * 查询用户积分
     * 
     * @param pointsId 用户积分主键
     * @return 用户积分
     */
    @Override
    public UserPoints selectUserPointsByPointsId(Long pointsId)
    {
        return userPointsMapper.selectUserPointsByPointsId(pointsId);
    }

    /**
     * 查询用户积分列表
     * 
     * @param userPoints 用户积分
     * @return 用户积分
     */
    @Override
    public List<UserPoints> selectUserPointsList(UserPoints userPoints)
    {
        return userPointsMapper.selectUserPointsList(userPoints);
    }

    /**
     * 新增用户积分
     * 
     * @param userPoints 用户积分
     * @return 结果
     */
    @Override
    public int insertUserPoints(UserPoints userPoints)
    {
        userPoints.setCreateTime(DateUtils.getNowDate());
        return userPointsMapper.insertUserPoints(userPoints);
    }

    /**
     * 修改用户积分
     * 
     * @param userPoints 用户积分
     * @return 结果
     */
    @Override
    public int updateUserPoints(UserPoints userPoints)
    {
        userPoints.setUpdateTime(DateUtils.getNowDate());
        return userPointsMapper.updateUserPoints(userPoints);
    }

    /**
     * 批量删除用户积分
     * 
     * @param pointsIds 需要删除的用户积分主键
     * @return 结果
     */
    @Override
    public int deleteUserPointsByPointsIds(Long[] pointsIds)
    {
        return userPointsMapper.deleteUserPointsByPointsIds(pointsIds);
    }

    /**
     * 删除用户积分信息
     * 
     * @param pointsId 用户积分主键
     * @return 结果
     */
    @Override
    public int deleteUserPointsByPointsId(Long pointsId)
    {
        return userPointsMapper.deleteUserPointsByPointsId(pointsId);
    }
}
