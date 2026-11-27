package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.UserPoints;

/**
 * 用户积分Service接口
 * 
 * @author zhimo
 * @date 2026-05-11
 */
public interface IUserPointsService 
{
    /**
     * 查询用户积分
     * 
     * @param pointsId 用户积分主键
     * @return 用户积分
     */
    public UserPoints selectUserPointsByPointsId(Long pointsId);

    /**
     * 查询用户积分列表
     * 
     * @param userPoints 用户积分
     * @return 用户积分集合
     */
    public List<UserPoints> selectUserPointsList(UserPoints userPoints);

    /**
     * 新增用户积分
     * 
     * @param userPoints 用户积分
     * @return 结果
     */
    public int insertUserPoints(UserPoints userPoints);

    /**
     * 修改用户积分
     * 
     * @param userPoints 用户积分
     * @return 结果
     */
    public int updateUserPoints(UserPoints userPoints);

    /**
     * 批量删除用户积分
     * 
     * @param pointsIds 需要删除的用户积分主键集合
     * @return 结果
     */
    public int deleteUserPointsByPointsIds(Long[] pointsIds);

    /**
     * 删除用户积分信息
     * 
     * @param pointsId 用户积分主键
     * @return 结果
     */
    public int deleteUserPointsByPointsId(Long pointsId);
}
