package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.AidOrder;

/**
 * 订单管理Service接口
 * 
 * @author ruoyi
 * @date 2026-05-07
 */
public interface IAidOrderService 
{
    /**
     * 查询订单管理
     * 
     * @param orderId 订单管理主键
     * @return 订单管理
     */
    public AidOrder selectAidOrderByOrderId(Long orderId);

    /**
     * 查询订单管理列表
     * 
     * @param aidOrder 订单管理
     * @return 订单管理集合
     */
    public List<AidOrder> selectAidOrderList(AidOrder aidOrder);

    /**
     * 新增订单管理
     * 
     * @param aidOrder 订单管理
     * @return 结果
     */
    public int insertAidOrder(AidOrder aidOrder);

    /**
     * 修改订单管理
     * 
     * @param aidOrder 订单管理
     * @return 结果
     */
    public int updateAidOrder(AidOrder aidOrder);

    /**
     * 批量删除订单管理
     * 
     * @param orderIds 需要删除的订单管理主键集合
     * @return 结果
     */
    public int deleteAidOrderByOrderIds(Long[] orderIds);

    /**
     * 删除订单管理信息
     * 
     * @param orderId 订单管理主键
     * @return 结果
     */
    public int deleteAidOrderByOrderId(Long orderId);
}
