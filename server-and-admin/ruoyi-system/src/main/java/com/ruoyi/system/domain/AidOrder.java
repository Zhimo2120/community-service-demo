package com.ruoyi.system.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 订单管理对象 aid_order
 *
 * @author ruoyi
 * @date 2026-05-07
 */
public class AidOrder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 订单ID */
    private Long orderId;

    /** 订单号 */
    @Excel(name = "订单号")
    private String orderNo;

    /** 商品ID */
    private Long itemId;

    /** 兑换数量 */
    @Excel(name = "兑换数量")
    private Integer quantity;

    /** 领取资助的人 */
    @Excel(name = "领取资助的人")
    private String receiverName;

    /** 分发资助物资的人 */
    @Excel(name = "分发资助物资的人")
    private String distributorName;

    /** 领取物资 */
    @Excel(name = "领取物资")
    private String receivedItems;

    /** 领取时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "领取时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date receiveTime;

    /** 领取地点 */
    @Excel(name = "领取地点")
    private String receiveLocation;

    /** 领取照片 */
    @Excel(name = "领取照片")
    private String receivePhoto;

    /** 订单状态（0待领取 1已领取 2已取消） */
    @Excel(name = "订单状态", readConverterExp = "0=待领取,1=已领取,2=已取消")
    private String orderStatus;

    public void setOrderId(Long orderId)
    {
        this.orderId = orderId;
    }

    public Long getOrderId()
    {
        return orderId;
    }

    public void setOrderNo(String orderNo)
    {
        this.orderNo = orderNo;
    }

    public String getOrderNo()
    {
        return orderNo;
    }

    public Long getItemId()
    {
        return itemId;
    }

    public void setItemId(Long itemId)
    {
        this.itemId = itemId;
    }

    public Integer getQuantity()
    {
        return quantity;
    }

    public void setQuantity(Integer quantity)
    {
        this.quantity = quantity;
    }

    public void setReceiverName(String receiverName)
    {
        this.receiverName = receiverName;
    }

    public String getReceiverName()
    {
        return receiverName;
    }

    public void setDistributorName(String distributorName)
    {
        this.distributorName = distributorName;
    }

    public String getDistributorName()
    {
        return distributorName;
    }

    public String getReceivedItems()
    {
        return receivedItems;
    }

    public void setReceivedItems(String receivedItems)
    {
        this.receivedItems = receivedItems;
    }

    public void setReceiveTime(Date receiveTime)
    {
        this.receiveTime = receiveTime;
    }

    public Date getReceiveTime()
    {
        return receiveTime;
    }

    public void setReceiveLocation(String receiveLocation)
    {
        this.receiveLocation = receiveLocation;
    }

    public String getReceiveLocation()
    {
        return receiveLocation;
    }

    public String getReceivePhoto()
    {
        return receivePhoto;
    }

    public void setReceivePhoto(String receivePhoto)
    {
        this.receivePhoto = receivePhoto;
    }

    public void setOrderStatus(String orderStatus)
    {
        this.orderStatus = orderStatus;
    }

    public String getOrderStatus()
    {
        return orderStatus;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("orderId", getOrderId())
                .append("orderNo", getOrderNo())
                .append("userId", getUserId())
                .append("itemId", getItemId())
                .append("quantity", getQuantity())
                .append("receiverName", getReceiverName())
                .append("distributorName", getDistributorName())
                .append("receivedItems", getReceivedItems())
                .append("receiveTime", getReceiveTime())
                .append("receiveLocation", getReceiveLocation())
                .append("receivePhoto", getReceivePhoto())
                .append("orderStatus", getOrderStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}