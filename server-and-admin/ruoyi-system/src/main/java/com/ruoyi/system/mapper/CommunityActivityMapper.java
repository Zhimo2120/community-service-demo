package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.CommunityActivity;

/**
 * 社区活动Mapper接口
 * 
 * @author zhimo
 * @date 2026-05-09
 */
public interface CommunityActivityMapper 
{
    /**
     * 查询社区活动
     * 
     * @param activityId 社区活动主键
     * @return 社区活动
     */
    public CommunityActivity selectCommunityActivityByActivityId(Long activityId);

    /**
     * 查询社区活动列表
     * 
     * @param communityActivity 社区活动
     * @return 社区活动集合
     */
    public List<CommunityActivity> selectCommunityActivityList(CommunityActivity communityActivity);

    /**
     * 新增社区活动
     * 
     * @param communityActivity 社区活动
     * @return 结果
     */
    public int insertCommunityActivity(CommunityActivity communityActivity);

    /**
     * 修改社区活动
     * 
     * @param communityActivity 社区活动
     * @return 结果
     */
    public int updateCommunityActivity(CommunityActivity communityActivity);

    /**
     * 删除社区活动
     * 
     * @param activityId 社区活动主键
     * @return 结果
     */
    public int deleteCommunityActivityByActivityId(Long activityId);

    /**
     * 批量删除社区活动
     * 
     * @param activityIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCommunityActivityByActivityIds(Long[] activityIds);
}
