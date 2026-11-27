package com.ruoyi.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.SupermarketItem;

/**
 * 物品管理Mapper接口
 *
 * @author ruoyi
 * @date 2026-05-06
 */
public interface SupermarketItemMapper
{
    /**
     * 查询物品管理
     *
     * @param itemId 物品管理主键
     * @return 物品管理
     */
    public SupermarketItem selectSupermarketItemByItemId(Long itemId);

    /**
     * 查询物品管理列表
     *
     * @param supermarketItem 物品管理
     * @return 物品管理集合
     */
    public List<SupermarketItem> selectSupermarketItemList(SupermarketItem supermarketItem);

    /**
     * App端查询可兑换物资列表
     * 只返回：已上架 + 全部社区物资 + 当前用户所在社区物资
     *
     * @param supermarketItem 物品管理
     * @return 物品管理集合
     */
    public List<SupermarketItem> selectAppSupermarketItemList(SupermarketItem supermarketItem);

    /**
     * 新增物品管理
     *
     * @param supermarketItem 物品管理
     * @return 结果
     */
    public int insertSupermarketItem(SupermarketItem supermarketItem);

    /**
     * 修改物品管理
     *
     * @param supermarketItem 物品管理
     * @return 结果
     */
    public int updateSupermarketItem(SupermarketItem supermarketItem);

    /**
     * 删除物品管理
     *
     * @param itemId 物品管理主键
     * @return 结果
     */
    public int deleteSupermarketItemByItemId(Long itemId);

    /**
     * 批量删除物品管理
     *
     * @param itemIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSupermarketItemByItemIds(Long[] itemIds);

    /**
     * 增加商品销量
     *
     * @param itemId 商品ID
     * @param quantity 增加数量
     * @return 结果
     */
    public int increaseSalesCount(@Param("itemId") Long itemId, @Param("quantity") Integer quantity);

    /**
     * 减少商品销量
     *
     * @param itemId 商品ID
     * @param quantity 减少数量
     * @return 结果
     */
    public int reduceSalesCount(@Param("itemId") Long itemId, @Param("quantity") Integer quantity);
}