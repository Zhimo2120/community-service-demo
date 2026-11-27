package com.ruoyi.system.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;

public class YsItemSku extends BaseEntity
{
    private Long skuId;
    private Long itemId;
    private String specOne;
    private String specTwo;
    private Integer stock;

    /** 销量 */
    @Excel(name = "销量")
    private Integer salesCount;

    private String remark;
    private String imageUrl;
    private BigDecimal price;

    public Long getSkuId()
    {
        return skuId;
    }

    public void setSkuId(Long skuId)
    {
        this.skuId = skuId;
    }

    public Long getItemId()
    {
        return itemId;
    }

    public void setItemId(Long itemId)
    {
        this.itemId = itemId;
    }

    public String getSpecOne()
    {
        return specOne;
    }

    public void setSpecOne(String specOne)
    {
        this.specOne = specOne;
    }

    public String getSpecTwo()
    {
        return specTwo;
    }

    public void setSpecTwo(String specTwo)
    {
        this.specTwo = specTwo;
    }

    public Integer getStock()
    {
        return stock;
    }

    public void setStock(Integer stock)
    {
        this.stock = stock;
    }

    public Integer getSalesCount()
    {
        return salesCount;
    }

    public void setSalesCount(Integer salesCount)
    {
        this.salesCount = salesCount;
    }

    @Override
    public String getRemark()
    {
        return remark;
    }

    @Override
    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public BigDecimal getPrice()
    {
        return price;
    }

    public void setPrice(BigDecimal price)
    {
        this.price = price;
    }

    public String getImageUrl()
    {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl)
    {
        this.imageUrl = imageUrl;
    }
}