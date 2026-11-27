package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import java.util.List;

/**
 * 物品管理对象 supermarket_item
 *
 * @author ruoyi
 * @date 2026-05-06
 */
public class SupermarketItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 物品ID */
    private Long itemId;

    /** 物品名称 */
    @Excel(name = "物品名称")
    private String itemName;

    /** 图片地址 */
    private String imageUrl;

    /** 分类 */
    @Excel(name = "分类")
    private String category;

    /** 品牌 */
    @Excel(name = "品牌")
    private String brand;

    /** 所属社区 */
    @Excel(name = "所属社区")
    private String communityName;

    /** 生产日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生产日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date productionDate;

    /** 保质期至 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "保质期至", width = 30, dateFormat = "yyyy-MM-dd")
    private Date expirationDate;

    /** 价格 */
    @Excel(name = "价格")
    private BigDecimal price;

    /** 库存数量 */
    @Excel(name = "库存数量")
    private Long stock;

    /** 销量 */
    @Excel(name = "销量")
    private Long salesCount;

    /** 状态（0未上架 1已上架） */
    @Excel(name = "状态", readConverterExp = "0=未上架,1=已上架")
    private String status;

    /** 慰问专用（0否 1是） */
    @Excel(name = "慰问专用", readConverterExp = "0=否,1=是")
    private String specialForCare;

    /** SKU规格库存列表 */
    private List<YsItemSku> skuList;

    public List<YsItemSku> getSkuList()
    {
        return skuList;
    }

    public void setSkuList(List<YsItemSku> skuList)
    {
        this.skuList = skuList;
    }

    public void setItemId(Long itemId)
    {
        this.itemId = itemId;
    }

    public Long getItemId()
    {
        return itemId;
    }

    public void setItemName(String itemName)
    {
        this.itemName = itemName;
    }

    public String getItemName()
    {
        return itemName;
    }

    public void setImageUrl(String imageUrl)
    {
        this.imageUrl = imageUrl;
    }

    public String getImageUrl()
    {
        return imageUrl;
    }

    public void setCategory(String category)
    {
        this.category = category;
    }

    public String getCategory()
    {
        return category;
    }

    public void setBrand(String brand)
    {
        this.brand = brand;
    }

    public String getBrand()
    {
        return brand;
    }

    public String getCommunityName()
    {
        return communityName;
    }

    public void setCommunityName(String communityName)
    {
        this.communityName = communityName;
    }

    public void setProductionDate(Date productionDate)
    {
        this.productionDate = productionDate;
    }

    public Date getProductionDate()
    {
        return productionDate;
    }

    public void setExpirationDate(Date expirationDate)
    {
        this.expirationDate = expirationDate;
    }

    public Date getExpirationDate()
    {
        return expirationDate;
    }

    public void setPrice(BigDecimal price)
    {
        this.price = price;
    }

    public BigDecimal getPrice()
    {
        return price;
    }

    public Long getStock()
    {
        return stock;
    }

    public void setStock(Long stock)
    {
        this.stock = stock;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setSpecialForCare(String specialForCare)
    {
        this.specialForCare = specialForCare;
    }

    public String getSpecialForCare()
    {
        return specialForCare;
    }

    public Long getSalesCount()
    {
        return salesCount;
    }

    public void setSalesCount(Long salesCount)
    {
        this.salesCount = salesCount;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("itemId", getItemId())
                .append("itemName", getItemName())
                .append("imageUrl", getImageUrl())
                .append("category", getCategory())
                .append("brand", getBrand())
                .append("communityName", getCommunityName())
                .append("productionDate", getProductionDate())
                .append("expirationDate", getExpirationDate())
                .append("price", getPrice())
                .append("stock", getStock())
                .append("salesCount", getSalesCount())
                .append("status", getStatus())
                .append("specialForCare", getSpecialForCare())
                .append("skuList", getSkuList())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}