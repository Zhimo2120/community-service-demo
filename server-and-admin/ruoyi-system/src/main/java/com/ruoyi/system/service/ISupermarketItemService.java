package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SupermarketItem;

/**
 * 物品管理Service接口
 *
 * @author ruoyi
 * @date 2026-05-06
 */
public interface ISupermarketItemService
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
     * 后台管理端使用：可以查询全部物品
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
     * 批量删除物品管理
     *
     * @param itemIds 需要删除的物品管理主键集合
     * @return 结果
     */
    public int deleteSupermarketItemByItemIds(Long[] itemIds);

    /**
     * 删除物品管理信息
     *
     * @param itemId 物品管理主键
     * @return 结果
     */
    public int deleteSupermarketItemByItemId(Long itemId);
}