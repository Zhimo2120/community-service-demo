package com.ruoyi.system.service.impl;

import java.util.List;

import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ruoyi.system.mapper.AidOrderMapper;
import com.ruoyi.system.mapper.SupermarketItemMapper;
import com.ruoyi.system.domain.AidOrder;
import com.ruoyi.system.service.IAidOrderService;

/**
 * 订单管理Service业务层处理
 *
 * @author ruoyi
 * @date 2026-05-07
 */
@Service
public class AidOrderServiceImpl implements IAidOrderService
{
    @Autowired
    private AidOrderMapper aidOrderMapper;

    @Autowired
    private SupermarketItemMapper supermarketItemMapper;

    /**
     * 查询订单管理
     *
     * @param orderId 订单管理主键
     * @return 订单管理
     */
    @Override
    public AidOrder selectAidOrderByOrderId(Long orderId)
    {
        return aidOrderMapper.selectAidOrderByOrderId(orderId);
    }

    /**
     * 查询订单管理列表
     *
     * @param aidOrder 订单管理
     * @return 订单管理
     */
    @Override
    public List<AidOrder> selectAidOrderList(AidOrder aidOrder)
    {
        return aidOrderMapper.selectAidOrderList(aidOrder);
    }

    /**
     * 新增订单管理
     *
     * @param aidOrder 订单管理
     * @return 结果
     */
    @Override
    public int insertAidOrder(AidOrder aidOrder)
    {
        aidOrder.setCreateTime(DateUtils.getNowDate());
        return aidOrderMapper.insertAidOrder(aidOrder);
    }

    /**
     * 修改订单管理
     *
     * @param aidOrder 订单管理
     * @return 结果
     */
    @Override
    public int updateAidOrder(AidOrder aidOrder)
    {
        aidOrder.setUpdateTime(DateUtils.getNowDate());
        return aidOrderMapper.updateAidOrder(aidOrder);
    }

    /**
     * 批量删除订单管理
     * 删除兑换记录时，同时减少对应商品销量
     *
     * @param orderIds 需要删除的订单管理主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteAidOrderByOrderIds(Long[] orderIds)
    {
        for (Long orderId : orderIds)
        {
            AidOrder aidOrder = aidOrderMapper.selectAidOrderByOrderId(orderId);

            if (aidOrder != null
                    && aidOrder.getItemId() != null
                    && aidOrder.getQuantity() != null)
            {
                supermarketItemMapper.reduceSalesCount(aidOrder.getItemId(), aidOrder.getQuantity());
            }
        }

        return aidOrderMapper.deleteAidOrderByOrderIds(orderIds);
    }

    /**
     * 删除订单管理信息
     * 删除兑换记录时，同时减少对应商品销量
     *
     * @param orderId 订单管理主键
     * @return 结果
     */
    @Override
    @Transactional
    public int deleteAidOrderByOrderId(Long orderId)
    {
        AidOrder aidOrder = aidOrderMapper.selectAidOrderByOrderId(orderId);

        if (aidOrder != null
                && aidOrder.getItemId() != null
                && aidOrder.getQuantity() != null)
        {
            supermarketItemMapper.reduceSalesCount(aidOrder.getItemId(), aidOrder.getQuantity());
        }

        return aidOrderMapper.deleteAidOrderByOrderId(orderId);
    }
}