package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.UserPointsRecord;

/**
 * 用户积分变化记录Mapper接口
 */
public interface UserPointsRecordMapper
{
    /**
     * 查询用户积分变化记录
     *
     * @param recordId 记录ID
     * @return 用户积分变化记录
     */
    public UserPointsRecord selectUserPointsRecordByRecordId(Long recordId);

    /**
     * 查询用户积分变化记录列表
     *
     * @param userPointsRecord 用户积分变化记录
     * @return 用户积分变化记录集合
     */
    public List<UserPointsRecord> selectUserPointsRecordList(UserPointsRecord userPointsRecord);

    /**
     * 新增用户积分变化记录
     *
     * @param userPointsRecord 用户积分变化记录
     * @return 结果
     */
    public int insertUserPointsRecord(UserPointsRecord userPointsRecord);

    /**
     * 修改用户积分变化记录
     *
     * @param userPointsRecord 用户积分变化记录
     * @return 结果
     */
    public int updateUserPointsRecord(UserPointsRecord userPointsRecord);

    /**
     * 删除用户积分变化记录
     *
     * @param recordId 记录ID
     * @return 结果
     */
    public int deleteUserPointsRecordByRecordId(Long recordId);

    /**
     * 批量删除用户积分变化记录
     *
     * @param recordIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUserPointsRecordByRecordIds(Long[] recordIds);
}