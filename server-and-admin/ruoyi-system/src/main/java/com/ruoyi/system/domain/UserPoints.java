package com.ruoyi.system.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 用户积分对象 user_points
 * 
 * @author zhimo
 * @date 2026-05-11
 */
public class UserPoints extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 积分ID */
    @Excel(name = "积分ID")
    private Long pointsId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 用户姓名 */
    @Excel(name = "用户姓名")
    private String userName;

    /** 当前积分 */
    @Excel(name = "当前积分")
    private BigDecimal points;

    public void setPointsId(Long pointsId) 
    {
        this.pointsId = pointsId;
    }

    public Long getPointsId() 
    {
        return pointsId;
    }

    public void setUserId(Long userId) 
    {
        this.userId = userId;
    }

    public Long getUserId() 
    {
        return userId;
    }

    public void setUserName(String userName) 
    {
        this.userName = userName;
    }

    public String getUserName() 
    {
        return userName;
    }

    public void setPoints(BigDecimal points) 
    {
        this.points = points;
    }

    public BigDecimal getPoints() 
    {
        return points;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("pointsId", getPointsId())
            .append("userId", getUserId())
            .append("userName", getUserName())
            .append("points", getPoints())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
