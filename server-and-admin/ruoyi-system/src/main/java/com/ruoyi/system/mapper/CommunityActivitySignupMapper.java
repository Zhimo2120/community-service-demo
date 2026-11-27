package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.CommunityActivitySignup;

/**
 * 活动报名Mapper接口
 * 
 * @author zhimo
 * @date 2026-05-09
 */
public interface CommunityActivitySignupMapper 
{
    /**
     * 查询活动报名
     * 
     * @param signupId 活动报名主键
     * @return 活动报名
     */
    public CommunityActivitySignup selectCommunityActivitySignupBySignupId(Long signupId);

    /**
     * 查询活动报名列表
     * 
     * @param communityActivitySignup 活动报名
     * @return 活动报名集合
     */
    public List<CommunityActivitySignup> selectCommunityActivitySignupList(CommunityActivitySignup communityActivitySignup);

    /**
     * 新增活动报名
     * 
     * @param communityActivitySignup 活动报名
     * @return 结果
     */
    public int insertCommunityActivitySignup(CommunityActivitySignup communityActivitySignup);

    /**
     * 修改活动报名
     * 
     * @param communityActivitySignup 活动报名
     * @return 结果
     */
    public int updateCommunityActivitySignup(CommunityActivitySignup communityActivitySignup);

    /**
     * 删除活动报名
     * 
     * @param signupId 活动报名主键
     * @return 结果
     */
    public int deleteCommunityActivitySignupBySignupId(Long signupId);

    /**
     * 批量删除活动报名
     * 
     * @param signupIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCommunityActivitySignupBySignupIds(Long[] signupIds);

    /**
     * 检查用户是否已经报名该活动
     *
     * @param communityActivitySignup 活动报名
     * @return 已报名数量
     */
    public int checkUserSignup(CommunityActivitySignup communityActivitySignup);
}
