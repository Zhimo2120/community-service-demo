package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 社区活动对象 community_activity
 *
 * @author zhimo
 * @date 2026-05-09
 */
public class CommunityActivity extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long activityId;

    @Excel(name = "活动标题")
    private String title;

    @Excel(name = "活动内容")
    private String content;

    @Excel(name = "活动地点")
    private String location;

    /** 社区联系人 */
    @Excel(name = "社区联系人")
    private String communityContact;

    /** 社区联系人电话 */
    @Excel(name = "社区联系人电话")
    private String communityContactPhone;

    /** 活动提供方 */
    @Excel(name = "活动提供方")
    private String providerName;

    /** 活动提供方电话 */
    @Excel(name = "活动提供方电话")
    private String providerPhone;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "活动时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date activityTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "报名截止时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deadline;

    /** 最低报名人数 */
    @Excel(name = "最低报名人数")
    private Long minCount;

    /** 人数上限 */
    @Excel(name = "人数上限")
    private Long limitCount;

    @Excel(name = "当前报名人数")
    private Long currentCount;

    @Excel(name = "活动状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 活动分类 */
    private String category;

    public void setActivityId(Long activityId)
    {
        this.activityId = activityId;
    }

    public Long getActivityId()
    {
        return activityId;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getTitle()
    {
        return title;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public String getContent()
    {
        return content;
    }

    public void setActivityTime(Date activityTime)
    {
        this.activityTime = activityTime;
    }

    public Date getActivityTime()
    {
        return activityTime;
    }

    public void setDeadline(Date deadline)
    {
        this.deadline = deadline;
    }

    public Date getDeadline()
    {
        return deadline;
    }

    public void setMinCount(Long minCount)
    {
        this.minCount = minCount;
    }

    public Long getMinCount()
    {
        return minCount;
    }

    public void setLimitCount(Long limitCount)
    {
        this.limitCount = limitCount;
    }

    public Long getLimitCount()
    {
        return limitCount;
    }

    public void setCurrentCount(Long currentCount)
    {
        this.currentCount = currentCount;
    }

    public Long getCurrentCount()
    {
        return currentCount;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setLocation(String location)
    {
        this.location = location;
    }

    public String getLocation()
    {
        return location;
    }

    public void setCommunityContact(String communityContact)
    {
        this.communityContact = communityContact;
    }

    public String getCommunityContact()
    {
        return communityContact;
    }

    public void setCommunityContactPhone(String communityContactPhone)
    {
        this.communityContactPhone = communityContactPhone;
    }

    public String getCommunityContactPhone()
    {
        return communityContactPhone;
    }

    public void setProviderName(String providerName)
    {
        this.providerName = providerName;
    }

    public String getProviderName()
    {
        return providerName;
    }

    public void setProviderPhone(String providerPhone)
    {
        this.providerPhone = providerPhone;
    }

    public String getProviderPhone()
    {
        return providerPhone;
    }

    public String getCategory()
    {
        return category;
    }

    public void setCategory(String category)
    {
        this.category = category;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("activityId", getActivityId())
                .append("title", getTitle())
                .append("content", getContent())
                .append("location", getLocation())
                .append("communityContact", getCommunityContact())
                .append("communityContactPhone", getCommunityContactPhone())
                .append("providerName", getProviderName())
                .append("providerPhone", getProviderPhone())
                .append("activityTime", getActivityTime())
                .append("deadline", getDeadline())
                .append("minCount", getMinCount())
                .append("limitCount", getLimitCount())
                .append("currentCount", getCurrentCount())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .append("category", getCategory())
                .toString();
    }
}