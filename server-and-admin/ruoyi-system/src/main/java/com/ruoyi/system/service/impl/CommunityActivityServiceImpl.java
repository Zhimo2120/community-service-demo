package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.CommunityActivityMapper;
import com.ruoyi.system.domain.CommunityActivity;
import com.ruoyi.system.service.ICommunityActivityService;

/**
 * 社区活动Service业务层处理
 * 
 * @author zhimo
 * @date 2026-05-09
 */
@Service
public class CommunityActivityServiceImpl implements ICommunityActivityService 
{
    @Autowired
    private CommunityActivityMapper communityActivityMapper;

    /**
     * 查询社区活动
     * 
     * @param activityId 社区活动主键
     * @return 社区活动
     */
    @Override
    public CommunityActivity selectCommunityActivityByActivityId(Long activityId)
    {
        return communityActivityMapper.selectCommunityActivityByActivityId(activityId);
    }

    /**
     * 查询社区活动列表
     * 
     * @param communityActivity 社区活动
     * @return 社区活动
     */
    @Override
    public List<CommunityActivity> selectCommunityActivityList(CommunityActivity communityActivity)
    {
        return communityActivityMapper.selectCommunityActivityList(communityActivity);
    }

    /**
     * 新增社区活动
     * 
     * @param communityActivity 社区活动
     * @return 结果
     */
    @Override
    public int insertCommunityActivity(CommunityActivity communityActivity)
    {
        communityActivity.setCreateTime(DateUtils.getNowDate());
        return communityActivityMapper.insertCommunityActivity(communityActivity);
    }

    /**
     * 修改社区活动
     * 
     * @param communityActivity 社区活动
     * @return 结果
     */
    @Override
    public int updateCommunityActivity(CommunityActivity communityActivity)
    {
        communityActivity.setUpdateTime(DateUtils.getNowDate());
        return communityActivityMapper.updateCommunityActivity(communityActivity);
    }

    /**
     * 批量删除社区活动
     * 
     * @param activityIds 需要删除的社区活动主键
     * @return 结果
     */
    @Override
    public int deleteCommunityActivityByActivityIds(Long[] activityIds)
    {
        return communityActivityMapper.deleteCommunityActivityByActivityIds(activityIds);
    }

    /**
     * 删除社区活动信息
     * 
     * @param activityId 社区活动主键
     * @return 结果
     */
    @Override
    public int deleteCommunityActivityByActivityId(Long activityId)
    {
        return communityActivityMapper.deleteCommunityActivityByActivityId(activityId);
    }
}
