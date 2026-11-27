package com.ruoyi.system.domain;

import java.math.BigDecimal;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 用户积分变化记录对象 user_points_record
 */
public class UserPointsRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long recordId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 用户姓名 */
    @Excel(name = "用户姓名")
    private String userName;

    /** 变化类型：add增加 deduct扣除 */
    @Excel(name = "变化类型")
    private String changeType;

    /** 变化积分 */
    @Excel(name = "变化积分")
    private BigDecimal changePoints;

    /** 变化前积分 */
    @Excel(name = "变化前积分")
    private BigDecimal beforePoints;

    /** 变化后积分 */
    @Excel(name = "变化后积分")
    private BigDecimal afterPoints;

    /** 来源类型：monthly/excel/exchange/manual */
    @Excel(name = "来源类型")
    private String sourceType;

    /** 来源说明 */
    @Excel(name = "来源说明")
    private String sourceDesc;

    public Long getRecordId()
    {
        return recordId;
    }

    public void setRecordId(Long recordId)
    {
        this.recordId = recordId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getUserName()
    {
        return userName;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getChangeType()
    {
        return changeType;
    }

    public void setChangeType(String changeType)
    {
        this.changeType = changeType;
    }

    public BigDecimal getChangePoints()
    {
        return changePoints;
    }

    public void setChangePoints(BigDecimal changePoints)
    {
        this.changePoints = changePoints;
    }

    public BigDecimal getBeforePoints()
    {
        return beforePoints;
    }

    public void setBeforePoints(BigDecimal beforePoints)
    {
        this.beforePoints = beforePoints;
    }

    public BigDecimal getAfterPoints()
    {
        return afterPoints;
    }

    public void setAfterPoints(BigDecimal afterPoints)
    {
        this.afterPoints = afterPoints;
    }

    public String getSourceType()
    {
        return sourceType;
    }

    public void setSourceType(String sourceType)
    {
        this.sourceType = sourceType;
    }

    public String getSourceDesc()
    {
        return sourceDesc;
    }

    public void setSourceDesc(String sourceDesc)
    {
        this.sourceDesc = sourceDesc;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("recordId", getRecordId())
                .append("userId", getUserId())
                .append("userName", getUserName())
                .append("changeType", getChangeType())
                .append("changePoints", getChangePoints())
                .append("beforePoints", getBeforePoints())
                .append("afterPoints", getAfterPoints())
                .append("sourceType", getSourceType())
                .append("sourceDesc", getSourceDesc())
                .append("createTime", getCreateTime())
                .append("remark", getRemark())
                .toString();
    }
}