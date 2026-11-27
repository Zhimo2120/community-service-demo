package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.YsItemSku;

/**
 * 物品SKU规格库存Mapper接口
 */
public interface YsItemSkuMapper
{
    /**
     * 根据物品ID查询SKU列表
     */
    public List<YsItemSku> selectYsItemSkuByItemId(Long itemId);

    /**
     * 新增SKU
     */
    public int insertYsItemSku(YsItemSku ysItemSku);

    /**
     * 根据物品ID删除SKU
     */
    public int deleteYsItemSkuByItemId(Long itemId);

    /**
     * 根据SKU ID查询SKU
     */
    public YsItemSku selectYsItemSkuBySkuId(Long skuId);

    /**
     * 修改SKU库存
     */
    public int updateYsItemSkuStock(
            @Param("skuId") Long skuId,
            @Param("stock") Integer stock
    );

    /**
     * 修改SKU库存和销量
     */
    public int updateYsItemSkuStockAndSales(
            @Param("skuId") Long skuId,
            @Param("stock") Integer stock,
            @Param("salesCount") Integer salesCount
    );
}