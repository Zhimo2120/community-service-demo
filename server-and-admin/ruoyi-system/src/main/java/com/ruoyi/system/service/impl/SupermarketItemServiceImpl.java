package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.system.mapper.SupermarketItemMapper;
import com.ruoyi.system.mapper.YsItemSkuMapper;
import com.ruoyi.system.domain.SupermarketItem;
import com.ruoyi.system.domain.YsItemSku;
import com.ruoyi.system.service.ISupermarketItemService;

/**
 * 物品管理Service业务层处理
 *
 * @author ruoyi
 * @date 2026-05-06
 */
@Service
public class SupermarketItemServiceImpl implements ISupermarketItemService
{
    @Autowired
    private SupermarketItemMapper supermarketItemMapper;

    @Autowired
    private YsItemSkuMapper ysItemSkuMapper;

    /**
     * 查询物品管理
     *
     * @param itemId 物品管理主键
     * @return 物品管理
     */
    @Override
    public SupermarketItem selectSupermarketItemByItemId(Long itemId)
    {
        SupermarketItem supermarketItem = supermarketItemMapper.selectSupermarketItemByItemId(itemId);

        if (supermarketItem != null)
        {
            List<YsItemSku> skuList = ysItemSkuMapper.selectYsItemSkuByItemId(itemId);
            supermarketItem.setSkuList(skuList);
        }

        return supermarketItem;
    }

    /**
     * 查询物品管理列表
     *
     * @param supermarketItem 物品管理
     * @return 物品管理集合
     */
    @Override
    public List<SupermarketItem> selectSupermarketItemList(SupermarketItem supermarketItem)
    {
        return supermarketItemMapper.selectSupermarketItemList(supermarketItem);
    }

    /**
     * App端查询可兑换物资列表
     * 只返回：已上架 + 全部社区物资 + 当前用户所在社区物资
     *
     * @param supermarketItem 物品管理
     * @return 物品管理集合
     */
    @Override
    public List<SupermarketItem> selectAppSupermarketItemList(SupermarketItem supermarketItem)
    {
        return supermarketItemMapper.selectAppSupermarketItemList(supermarketItem);
    }

    /**
     * 新增物品管理
     *
     * @param supermarketItem 物品管理
     * @return 结果
     */
    @Override
    @Transactional
    public int insertSupermarketItem(SupermarketItem supermarketItem)
    {
        supermarketItem.setCreateTime(DateUtils.getNowDate());

        // 新增物品时，销量默认 0
        if (supermarketItem.getSalesCount() == null)
        {
            supermarketItem.setSalesCount(0L);
        }

        // 如果填写了 SKU，则自动计算总库存
        supermarketItem.setStock(calcSkuTotalStock(supermarketItem.getSkuList()));

        int rows = supermarketItemMapper.insertSupermarketItem(supermarketItem);

        // 新增物品后，保存 SKU
        insertSkuList(supermarketItem);

        return rows;
    }

    /**
     * 修改物品管理
     *
     * @param supermarketItem 物品管理
     * @return 结果
     */
    @Override
    @Transactional
    public int updateSupermarketItem(SupermarketItem supermarketItem)
    {
        supermarketItem.setUpdateTime(DateUtils.getNowDate());

        // 如果填写了 SKU，则自动计算总库存
        supermarketItem.setStock(calcSkuTotalStock(supermarketItem.getSkuList()));

        int rows = supermarketItemMapper.updateSupermarketItem(supermarketItem);

        // 修改时：先删除旧 SKU，再保存新 SKU
        ysItemSkuMapper.deleteYsItemSkuByItemId(supermarketItem.getItemId());
        insertSkuList(supermarketItem);

        return rows;
    }

    /**
     * 批量删除物品管理
     *
     * @param itemIds 需要删除的物品管理主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteSupermarketItemByItemIds(Long[] itemIds)
    {
        if (itemIds != null)
        {
            for (Long itemId : itemIds)
            {
                ysItemSkuMapper.deleteYsItemSkuByItemId(itemId);
            }
        }

        return supermarketItemMapper.deleteSupermarketItemByItemIds(itemIds);
    }

    /**
     * 删除物品管理信息
     *
     * @param itemId 物品管理主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteSupermarketItemByItemId(Long itemId)
    {
        ysItemSkuMapper.deleteYsItemSkuByItemId(itemId);
        return supermarketItemMapper.deleteSupermarketItemByItemId(itemId);
    }

    /**
     * 保存 SKU 列表
     */
    private void insertSkuList(SupermarketItem supermarketItem)
    {
        List<YsItemSku> skuList = supermarketItem.getSkuList();

        if (skuList == null || skuList.isEmpty())
        {
            return;
        }

        for (YsItemSku sku : skuList)
        {
            sku.setItemId(supermarketItem.getItemId());
            sku.setCreateTime(DateUtils.getNowDate());
            ysItemSkuMapper.insertYsItemSku(sku);
        }
    }

    /**
     * 计算 SKU 总库存
     */
    private Long calcSkuTotalStock(List<YsItemSku> skuList)
    {
        if (skuList == null || skuList.isEmpty())
        {
            return 0L;
        }

        long total = 0L;

        for (YsItemSku sku : skuList)
        {
            if (sku.getStock() != null)
            {
                total += sku.getStock();
            }
        }

        return total;
    }
}