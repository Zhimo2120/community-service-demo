package com.ruoyi.system.service.impl;

import java.util.List;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.system.mapper.CommunityActivitySignupMapper;
import com.ruoyi.system.mapper.CommunityActivityMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.domain.CommunityActivitySignup;
import com.ruoyi.system.domain.CommunityActivity;
import com.ruoyi.system.service.ICommunityActivitySignupService;

/**
 * 活动报名Service业务层处理
 *
 * @author zhimo
 * @date 2026-05-09
 */
@Service
public class CommunityActivitySignupServiceImpl implements ICommunityActivitySignupService
{
    @Autowired
    private CommunityActivityMapper communityActivityMapper;

    @Autowired
    private CommunityActivitySignupMapper communityActivitySignupMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 查询活动报名
     *
     * @param signupId 活动报名主键
     * @return 活动报名
     */
    @Override
    public CommunityActivitySignup selectCommunityActivitySignupBySignupId(Long signupId)
    {
        return communityActivitySignupMapper.selectCommunityActivitySignupBySignupId(signupId);
    }

    /**
     * 查询活动报名列表
     *
     * @param communityActivitySignup 活动报名
     * @return 活动报名
     */
    @Override
    public List<CommunityActivitySignup> selectCommunityActivitySignupList(CommunityActivitySignup communityActivitySignup)
    {
        return communityActivitySignupMapper.selectCommunityActivitySignupList(communityActivitySignup);
    }

    /**
     * 新增活动报名
     *
     * @param communityActivitySignup 活动报名
     * @return 结果
     */
    @Override
    @Transactional
    public int insertCommunityActivitySignup(CommunityActivitySignup communityActivitySignup)
    {
        communityActivitySignup.setCreateTime(DateUtils.getNowDate());

        // 新增报名时，自动设置报名时间
        if (communityActivitySignup.getSignupTime() == null)
        {
            communityActivitySignup.setSignupTime(DateUtils.getNowDate());
        }

        if (communityActivitySignup.getActivityId() == null)
        {
            throw new RuntimeException("活动ID不能为空");
        }

        if (communityActivitySignup.getUserId() == null)
        {
            throw new RuntimeException("用户ID不能为空");
        }

        // 根据 userId 查询用户信息，自动补充手机号
        SysUser sysUser = sysUserMapper.selectUserById(communityActivitySignup.getUserId());

        if (sysUser != null)
        {
            if (communityActivitySignup.getPhone() == null || "".equals(communityActivitySignup.getPhone()))
            {
                communityActivitySignup.setPhone(sysUser.getPhonenumber());
            }

            if (communityActivitySignup.getUserName() == null || "".equals(communityActivitySignup.getUserName()))
            {
                communityActivitySignup.setUserName(sysUser.getNickName());
            }
        }

        // 查询活动
        CommunityActivity activity = communityActivityMapper.selectCommunityActivityByActivityId(communityActivitySignup.getActivityId());

        if (activity == null)
        {
            throw new RuntimeException("活动不存在");
        }

        // 判断活动状态：CommunityActivity 里 status 是 0正常 1停用
        if (!"0".equals(activity.getStatus()))
        {
            throw new RuntimeException("活动已停用，无法报名");
        }

        // 判断活动是否已截止
        if (activity.getDeadline() != null && DateUtils.getNowDate().after(activity.getDeadline()))
        {
            throw new RuntimeException("活动已截止，无法报名");
        }

        // 判断是否重复报名
        int count = communityActivitySignupMapper.checkUserSignup(communityActivitySignup);
        if (count > 0)
        {
            throw new RuntimeException("你已经报名过该活动，不能重复报名");
        }

        // 判断人数是否已满
        Long limitCount = activity.getLimitCount();
        Long currentCount = activity.getCurrentCount() == null ? 0L : activity.getCurrentCount();

        if (limitCount != null && limitCount > 0 && currentCount >= limitCount)
        {
            throw new RuntimeException("活动人数已满，无法报名");
        }

        // 新增报名记录
        int rows = communityActivitySignupMapper.insertCommunityActivitySignup(communityActivitySignup);

        // 报名成功后，当前报名人数 +1
        if (rows > 0)
        {
            activity.setCurrentCount(currentCount + 1);
            activity.setUpdateTime(DateUtils.getNowDate());
            communityActivityMapper.updateCommunityActivity(activity);
        }

        return rows;
    }

    /**
     * 修改活动报名
     *
     * @param communityActivitySignup 活动报名
     * @return 结果
     */
    @Override
    public int updateCommunityActivitySignup(CommunityActivitySignup communityActivitySignup)
    {
        communityActivitySignup.setUpdateTime(DateUtils.getNowDate());
        return communityActivitySignupMapper.updateCommunityActivitySignup(communityActivitySignup);
    }

    /**
     * 批量删除活动报名
     *
     * @param signupIds 需要删除的活动报名主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCommunityActivitySignupBySignupIds(Long[] signupIds)
    {
        if (signupIds == null || signupIds.length == 0)
        {
            return 0;
        }

        int rows = 0;

        for (Long signupId : signupIds)
        {
            rows += deleteCommunityActivitySignupBySignupId(signupId);
        }

        return rows;
    }

    /**
     * 删除活动报名信息
     *
     * @param signupId 活动报名主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteCommunityActivitySignupBySignupId(Long signupId)
    {
        // 1. 删除前先查报名记录，拿到 activityId
        CommunityActivitySignup signup = communityActivitySignupMapper.selectCommunityActivitySignupBySignupId(signupId);

        // 2. 删除报名记录
        int rows = communityActivitySignupMapper.deleteCommunityActivitySignupBySignupId(signupId);

        // 3. 删除成功后，活动当前报名人数 -1
        if (rows > 0 && signup != null && signup.getActivityId() != null)
        {
            decreaseActivityCurrentCount(signup.getActivityId());
        }

        return rows;
    }

    /**
     * 活动当前报名人数 -1
     *
     * @param activityId 活动ID
     */
    private void decreaseActivityCurrentCount(Long activityId)
    {
        CommunityActivity activity = communityActivityMapper.selectCommunityActivityByActivityId(activityId);

        if (activity == null)
        {
            return;
        }

        Long currentCount = activity.getCurrentCount() == null ? 0L : activity.getCurrentCount();

        if (currentCount > 0)
        {
            activity.setCurrentCount(currentCount - 1);
        }
        else
        {
            activity.setCurrentCount(0L);
        }

        activity.setUpdateTime(DateUtils.getNowDate());
        communityActivityMapper.updateCommunityActivity(activity);
    }
}