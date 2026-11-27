package com.ruoyi.system.controller;

import java.util.List;
import java.util.UUID;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.domain.AidOrder;
import com.ruoyi.system.service.IAidOrderService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 订单管理Controller
 *
 * App端生成的是兑换订单；
 * 后台新增生成的是慰问订单。
 *
 * @author ruoyi
 * @date 2026-05-07
 */
@RestController
@RequestMapping("/system/order")
public class AidOrderController extends BaseController
{
    @Autowired
    private IAidOrderService aidOrderService;

    /**
     * 查询订单管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:order:list')")
    @GetMapping("/list")
    public TableDataInfo list(AidOrder aidOrder)
    {
        startPage();
        List<AidOrder> list = aidOrderService.selectAidOrderList(aidOrder);
        return getDataTable(list);
    }

    /**
     * 导出订单管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:order:export')")
    @Log(title = "订单管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AidOrder aidOrder)
    {
        List<AidOrder> list = aidOrderService.selectAidOrderList(aidOrder);
        ExcelUtil<AidOrder> util = new ExcelUtil<AidOrder>(AidOrder.class);
        util.exportExcel(response, list, "订单管理数据");
    }

    /**
     * 获取订单管理详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:order:query')")
    @GetMapping(value = "/{orderId}")
    public AjaxResult getInfo(@PathVariable("orderId") Long orderId)
    {
        return success(aidOrderService.selectAidOrderByOrderId(orderId));
    }

    /**
     * 新增订单管理
     *
     * 注意：
     * 后台点击新增时，表示新增“慰问订单”。
     * 订单号由系统自动生成。
     * 订单状态默认已领取。
     * 如果没有选择慰问时间，则默认当前时间。
     */
    @PreAuthorize("@ss.hasPermi('system:order:add')")
    @Log(title = "订单管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody AidOrder aidOrder)
    {
        if (aidOrder == null)
        {
            return AjaxResult.error("订单信息不能为空");
        }

        // 后台新增慰问订单：订单号自动生成
        if (aidOrder.getOrderNo() == null || "".equals(aidOrder.getOrderNo()))
        {
            String orderNo = "WM" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4);
            aidOrder.setOrderNo(orderNo);
        }

        // 后台新增慰问订单：默认已领取
        if (aidOrder.getOrderStatus() == null || "".equals(aidOrder.getOrderStatus()))
        {
            aidOrder.setOrderStatus("1");
        }

        // 后台新增慰问订单：如果没填慰问时间，默认当前时间
        if (aidOrder.getReceiveTime() == null)
        {
            aidOrder.setReceiveTime(DateUtils.getNowDate());
        }

        // 新增时设置创建时间
        if (aidOrder.getCreateTime() == null)
        {
            aidOrder.setCreateTime(DateUtils.getNowDate());
        }

        // 防止空值显示异常
        if (aidOrder.getReceiveLocation() == null)
        {
            aidOrder.setReceiveLocation("");
        }

        if (aidOrder.getReceivePhoto() == null)
        {
            aidOrder.setReceivePhoto("");
        }

        if (aidOrder.getRemark() == null)
        {
            aidOrder.setRemark("");
        }

        return toAjax(aidOrderService.insertAidOrder(aidOrder));
    }

    /**
     * 修改订单管理
     */
    @PreAuthorize("@ss.hasPermi('system:order:edit')")
    @Log(title = "订单管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody AidOrder aidOrder)
    {
        if (aidOrder == null)
        {
            return AjaxResult.error("订单信息不能为空");
        }

        aidOrder.setUpdateTime(DateUtils.getNowDate());

        return toAjax(aidOrderService.updateAidOrder(aidOrder));
    }

    /**
     * 删除订单管理
     */
    @PreAuthorize("@ss.hasPermi('system:order:remove')")
    @Log(title = "订单管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{orderIds}")
    public AjaxResult remove(@PathVariable Long[] orderIds)
    {
        return toAjax(aidOrderService.deleteAidOrderByOrderIds(orderIds));
    }
}