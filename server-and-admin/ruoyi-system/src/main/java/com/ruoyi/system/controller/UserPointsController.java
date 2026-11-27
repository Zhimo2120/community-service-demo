package com.ruoyi.system.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

import com.ruoyi.system.domain.UserPoints;
import com.ruoyi.system.domain.UserPointsRecord;
import com.ruoyi.system.domain.SupermarketItem;
import com.ruoyi.system.domain.YsItemSku;
import com.ruoyi.system.mapper.UserPointsMapper;
import com.ruoyi.system.mapper.UserPointsRecordMapper;
import com.ruoyi.system.mapper.SupermarketItemMapper;
import com.ruoyi.system.mapper.YsItemSkuMapper;
import com.ruoyi.system.service.IUserPointsService;

import com.ruoyi.system.domain.AidOrder;
import com.ruoyi.system.mapper.AidOrderMapper;

/**
 * 用户积分Controller
 *
 * @author zhimo
 * @date 2026-05-11
 */
@RestController
@RequestMapping("/system/points")
public class UserPointsController extends BaseController
{
    @Autowired
    private IUserPointsService userPointsService;

    @Autowired
    private UserPointsMapper userPointsMapper;

    @Autowired
    private UserPointsRecordMapper userPointsRecordMapper;

    @Autowired
    private SupermarketItemMapper supermarketItemMapper;

    @Autowired
    private YsItemSkuMapper ysItemSkuMapper;

    @Autowired
    private AidOrderMapper aidOrderMapper;

    /**
     * 一次性导入发放积分Excel对象
     * Excel表头：用户ID、用户姓名、发放积分、备注
     */
    public static class OncePointsImport
    {
        /** 用户ID */
        @Excel(name = "用户ID")
        private Long userId;

        /** 用户姓名 */
        @Excel(name = "用户姓名")
        private String userName;

        /** 发放积分 */
        @Excel(name = "发放积分")
        private BigDecimal points;

        /** 备注 */
        @Excel(name = "备注")
        private String remark;

        public Long getUserId()
        {
            return userId;
        }

        public void setUserId(Long userId)
        {
            this.userId = userId;
        }

        public String getUserName()
        {
            return userName;
        }

        public void setUserName(String userName)
        {
            this.userName = userName;
        }

        public BigDecimal getPoints()
        {
            return points;
        }

        public void setPoints(BigDecimal points)
        {
            this.points = points;
        }

        public String getRemark()
        {
            return remark;
        }

        public void setRemark(String remark)
        {
            this.remark = remark;
        }
    }

    /**
     * 查询用户积分列表
     */
    @PreAuthorize("@ss.hasPermi('system:points:list')")
    @GetMapping("/list")
    public TableDataInfo list(UserPoints userPoints)
    {
        startPage();
        List<UserPoints> list = userPointsService.selectUserPointsList(userPoints);
        return getDataTable(list);
    }

    /**
     * 导出用户积分列表
     */
    @PreAuthorize("@ss.hasPermi('system:points:export')")
    @Log(title = "用户积分", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UserPoints userPoints)
    {
        List<UserPoints> list = userPointsService.selectUserPointsList(userPoints);
        ExcelUtil<UserPoints> util = new ExcelUtil<UserPoints>(UserPoints.class);
        util.exportExcel(response, list, "用户积分数据");
    }

    /**
     * 一次性导入发放积分
     * Excel表头：用户ID、用户姓名、发放积分、备注
     * 导入后会立刻给用户加积分，只执行一次，不会保存成每月发放规则
     */
    @PreAuthorize("@ss.hasPermi('system:points:add')")
    @Log(title = "一次性导入发放积分", businessType = BusinessType.IMPORT)
    @PostMapping("/importOnce")
    @Transactional
    public AjaxResult importOnce(MultipartFile file) throws Exception
    {
        if (file == null || file.isEmpty())
        {
            return AjaxResult.error("请选择要导入的Excel文件");
        }

        ExcelUtil<OncePointsImport> util = new ExcelUtil<OncePointsImport>(OncePointsImport.class);
        List<OncePointsImport> list = util.importExcel(file.getInputStream());

        if (list == null || list.size() == 0)
        {
            return AjaxResult.error("导入数据不能为空");
        }

        int successCount = 0;
        int failCount = 0;
        StringBuilder failMsg = new StringBuilder();

        for (int i = 0; i < list.size(); i++)
        {
            OncePointsImport row = list.get(i);
            int rowNum = i + 2;

            if (row == null)
            {
                failCount++;
                failMsg.append("第").append(rowNum).append("行：数据为空；");
                continue;
            }

            Long userId = row.getUserId();
            String userName = row.getUserName();
            BigDecimal addPoints = row.getPoints();
            String remark = row.getRemark();

            if (userId == null)
            {
                failCount++;
                failMsg.append("第").append(rowNum).append("行：用户ID不能为空；");
                continue;
            }

            if (addPoints == null)
            {
                failCount++;
                failMsg.append("第").append(rowNum).append("行：发放积分不能为空；");
                continue;
            }

            if (addPoints.compareTo(BigDecimal.ZERO) <= 0)
            {
                failCount++;
                failMsg.append("第").append(rowNum).append("行：发放积分必须大于0；");
                continue;
            }

            UserPoints query = new UserPoints();
            query.setUserId(userId);

            List<UserPoints> pointsList = userPointsMapper.selectUserPointsList(query);

            UserPoints userPoints;
            BigDecimal beforePoints;
            BigDecimal afterPoints;

            if (pointsList == null || pointsList.size() == 0)
            {
                beforePoints = BigDecimal.ZERO;
                afterPoints = beforePoints.add(addPoints);

                userPoints = new UserPoints();
                userPoints.setUserId(userId);

                if (userName != null && !"".equals(userName))
                {
                    userPoints.setUserName(userName);
                }
                else
                {
                    userPoints.setUserName("");
                }

                userPoints.setPoints(afterPoints);
                userPoints.setCreateTime(DateUtils.getNowDate());
                userPoints.setUpdateTime(DateUtils.getNowDate());

                userPointsMapper.insertUserPoints(userPoints);
            }
            else
            {
                userPoints = pointsList.get(0);

                beforePoints = userPoints.getPoints();
                if (beforePoints == null)
                {
                    beforePoints = BigDecimal.ZERO;
                }

                afterPoints = beforePoints.add(addPoints);

                userPoints.setPoints(afterPoints);

                if (userName != null && !"".equals(userName))
                {
                    userPoints.setUserName(userName);
                }

                userPoints.setUpdateTime(DateUtils.getNowDate());

                userPointsMapper.updateUserPoints(userPoints);
            }

            UserPointsRecord record = new UserPointsRecord();
            record.setUserId(userId);

            if (userName != null && !"".equals(userName))
            {
                record.setUserName(userName);
            }
            else
            {
                record.setUserName(userPoints.getUserName());
            }

            record.setChangeType("add");
            record.setChangePoints(addPoints);
            record.setBeforePoints(beforePoints);
            record.setAfterPoints(afterPoints);
            record.setSourceType("import_once");
            record.setSourceDesc("批量发放积分");
            record.setCreateTime(DateUtils.getNowDate());

            if (remark != null && !"".equals(remark))
            {
                record.setRemark(remark);
            }
            else
            {
                record.setRemark("批量发放积分");
            }

            userPointsRecordMapper.insertUserPointsRecord(record);

            successCount++;
        }

        if (failCount > 0)
        {
            return AjaxResult.success("导入完成，成功 " + successCount + " 条，失败 " + failCount + " 条。失败原因：" + failMsg);
        }

        return AjaxResult.success("导入成功，共发放 " + successCount + " 条积分");
    }

    /**
     * 获取用户积分详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:points:query')")
    @GetMapping(value = "/{pointsId}")
    public AjaxResult getInfo(@PathVariable("pointsId") Long pointsId)
    {
        return success(userPointsService.selectUserPointsByPointsId(pointsId));
    }

    /**
     * App端查询当前用户积分
     */
    @GetMapping("/app/current/{userId}")
    public AjaxResult getCurrentPoints(@PathVariable("userId") Long userId)
    {
        if (userId == null)
        {
            return AjaxResult.error("用户ID不能为空");
        }

        UserPoints query = new UserPoints();
        query.setUserId(userId);

        List<UserPoints> pointsList = userPointsMapper.selectUserPointsList(query);

        if (pointsList == null || pointsList.size() == 0)
        {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", userId);
            data.put("userName", "");
            data.put("points", BigDecimal.ZERO);

            return AjaxResult.success(data);
        }

        UserPoints userPoints = pointsList.get(0);

        BigDecimal points = userPoints.getPoints();
        if (points == null)
        {
            points = BigDecimal.ZERO;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("userId", userPoints.getUserId());
        data.put("userName", userPoints.getUserName());
        data.put("points", points);

        return AjaxResult.success(data);
    }

    /**
     * App端查询积分变化记录
     */
    @GetMapping("/app/record/list/{userId}")
    public AjaxResult getPointsRecordList(@PathVariable("userId") Long userId)
    {
        if (userId == null)
        {
            return AjaxResult.error("用户ID不能为空");
        }

        UserPointsRecord query = new UserPointsRecord();
        query.setUserId(userId);

        List<UserPointsRecord> list = userPointsRecordMapper.selectUserPointsRecordList(query);

        return AjaxResult.success(list);
    }

    /**
     * 新增用户积分
     */
    @PreAuthorize("@ss.hasPermi('system:points:add')")
    @Log(title = "用户积分", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UserPoints userPoints)
    {
        return toAjax(userPointsService.insertUserPoints(userPoints));
    }

    /**
     * 修改用户积分
     */
    @PreAuthorize("@ss.hasPermi('system:points:edit')")
    @Log(title = "用户积分", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UserPoints userPoints)
    {
        return toAjax(userPointsService.updateUserPoints(userPoints));
    }

    /**
     * 删除用户积分
     */
    @PreAuthorize("@ss.hasPermi('system:points:remove')")
    @Log(title = "用户积分", businessType = BusinessType.DELETE)
    @DeleteMapping("/{pointsIds}")
    public AjaxResult remove(@PathVariable Long[] pointsIds)
    {
        return toAjax(userPointsService.deleteUserPointsByPointsIds(pointsIds));
    }

    /**
     * App端兑换物品
     * 需要传 userId、userName、itemId、skuId、quantity
     */
    @PostMapping("/exchange")
    @Transactional
    public AjaxResult exchange(@RequestBody Map<String, Object> params)
    {
        if (params.get("userId") == null)
        {
            return AjaxResult.error("用户ID不能为空");
        }

        if (params.get("itemId") == null)
        {
            return AjaxResult.error("商品ID不能为空");
        }

        if (params.get("skuId") == null)
        {
            return AjaxResult.error("请选择商品规格");
        }

        Long userId = Long.valueOf(params.get("userId").toString());
        Long itemId = Long.valueOf(params.get("itemId").toString());
        Long skuId = Long.valueOf(params.get("skuId").toString());
        String userName = params.get("userName") == null ? "" : params.get("userName").toString();

        Integer quantity = 1;
        if (params.get("quantity") != null && !"".equals(params.get("quantity").toString()))
        {
            quantity = Integer.valueOf(params.get("quantity").toString());
        }

        if (quantity == null || quantity <= 0)
        {
            return AjaxResult.error("兑换数量必须大于0");
        }

        SupermarketItem item = supermarketItemMapper.selectSupermarketItemByItemId(itemId);
        if (item == null)
        {
            return AjaxResult.error("商品不存在");
        }

        if (!"1".equals(item.getStatus()))
        {
            return AjaxResult.error("该商品未上架，不能兑换");
        }

        if (!"0".equals(item.getSpecialForCare()))
        {
            return AjaxResult.error("该物资不是兑换物资，不能使用积分兑换");
        }

        YsItemSku sku = ysItemSkuMapper.selectYsItemSkuBySkuId(skuId);
        if (sku == null)
        {
            return AjaxResult.error("商品规格不存在");
        }

        if (sku.getItemId() == null || !sku.getItemId().equals(itemId))
        {
            return AjaxResult.error("商品规格和商品不匹配");
        }

        Integer skuStock = sku.getStock();
        if (skuStock == null || skuStock <= 0)
        {
            return AjaxResult.error("该规格库存不足");
        }

        if (skuStock < quantity)
        {
            return AjaxResult.error("该规格库存不足，当前库存：" + skuStock);
        }

        Long itemStock = item.getStock();
        if (itemStock == null || itemStock <= 0)
        {
            return AjaxResult.error("商品库存不足");
        }

        if (itemStock < quantity)
        {
            return AjaxResult.error("商品库存不足，当前库存：" + itemStock);
        }

        BigDecimal price = sku.getPrice();

        if (price == null)
        {
            price = item.getPrice();
        }

        if (price == null)
        {
            price = BigDecimal.ZERO;
        }

        BigDecimal totalPrice = price.multiply(new BigDecimal(quantity.toString()));

        UserPoints query = new UserPoints();
        query.setUserId(userId);

        List<UserPoints> pointsList = userPointsMapper.selectUserPointsList(query);

        if (pointsList == null || pointsList.size() == 0)
        {
            return AjaxResult.error("用户积分信息不存在");
        }

        UserPoints userPoints = pointsList.get(0);
        BigDecimal currentPoints = userPoints.getPoints();

        if (currentPoints == null)
        {
            currentPoints = BigDecimal.ZERO;
        }

        if (currentPoints.compareTo(totalPrice) < 0)
        {
            return AjaxResult.error("积分不足，需要：" + totalPrice + "，当前：" + currentPoints);
        }

        BigDecimal afterPoints = currentPoints.subtract(totalPrice);

        userPoints.setPoints(afterPoints);
        userPoints.setUpdateTime(DateUtils.getNowDate());
        userPointsMapper.updateUserPoints(userPoints);

        UserPointsRecord pointsRecord = new UserPointsRecord();
        pointsRecord.setUserId(userId);

        if (userName != null && !"".equals(userName))
        {
            pointsRecord.setUserName(userName);
        }
        else
        {
            pointsRecord.setUserName(userPoints.getUserName());
        }

        pointsRecord.setChangeType("deduct");
        pointsRecord.setChangePoints(totalPrice);
        pointsRecord.setBeforePoints(currentPoints);
        pointsRecord.setAfterPoints(afterPoints);
        pointsRecord.setSourceType("exchange");
        pointsRecord.setSourceDesc("兑换：" + item.getItemName() + " × " + quantity);
        pointsRecord.setCreateTime(DateUtils.getNowDate());
        pointsRecord.setRemark("兑换物品扣除积分");

        userPointsRecordMapper.insertUserPointsRecord(pointsRecord);

        Integer oldSkuSalesCount = sku.getSalesCount() == null ? 0 : sku.getSalesCount();

        ysItemSkuMapper.updateYsItemSkuStockAndSales(
                skuId,
                skuStock - quantity,
                oldSkuSalesCount + quantity
        );

        item.setStock(itemStock - quantity);

        Long oldSalesCount = item.getSalesCount() == null ? 0L : item.getSalesCount();
        item.setSalesCount(oldSalesCount + quantity.longValue());

        item.setUpdateTime(DateUtils.getNowDate());
        supermarketItemMapper.updateSupermarketItem(item);

        AidOrder order = new AidOrder();

        String orderNo = "EX" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4);

        String skuText = "";
        if (sku.getSpecOne() != null && !"".equals(sku.getSpecOne()))
        {
            skuText += sku.getSpecOne();
        }
        if (sku.getSpecTwo() != null && !"".equals(sku.getSpecTwo()))
        {
            if (!"".equals(skuText))
            {
                skuText += "/";
            }
            skuText += sku.getSpecTwo();
        }

        String itemText = item.getItemName();
        if (!"".equals(skuText))
        {
            itemText = item.getItemName() + "（" + skuText + "）";
        }

        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setItemId(itemId);
        order.setQuantity(quantity);

        if (userName != null && !"".equals(userName))
        {
            order.setReceiverName(userName);
        }
        else
        {
            order.setReceiverName(userPoints.getUserName());
        }

        order.setDistributorName("线上兑换");
        order.setReceivedItems(itemText + " × " + quantity);
        order.setCreateTime(DateUtils.getNowDate());
        order.setReceiveTime(null);
        order.setReceiveLocation("");
        order.setReceivePhoto("");
        order.setOrderStatus("0");

        order.setRemark(
                "单件积分：" + price + "，消耗积分：" + totalPrice
        );

        aidOrderMapper.insertAidOrder(order);

        return AjaxResult.success("兑换成功，消耗积分：" + totalPrice);
    }

    /**
     * App端确认领取兑换物资
     */
    @PutMapping("/exchange/receive/{orderId}")
    @Transactional
    public AjaxResult receiveExchange(@PathVariable("orderId") Long orderId)
    {
        if (orderId == null)
        {
            return AjaxResult.error("订单ID不能为空");
        }

        AidOrder order = aidOrderMapper.selectAidOrderByOrderId(orderId);

        if (order == null)
        {
            return AjaxResult.error("兑换记录不存在");
        }

        if ("1".equals(order.getOrderStatus()))
        {
            return AjaxResult.error("该物资已领取");
        }

        if ("2".equals(order.getOrderStatus()))
        {
            return AjaxResult.error("已取消的兑换记录不能领取");
        }

        order.setOrderStatus("1");
        order.setReceiveTime(DateUtils.getNowDate());

        if (order.getReceiveLocation() == null)
        {
            order.setReceiveLocation("");
        }

        if (order.getReceivePhoto() == null)
        {
            order.setReceivePhoto("");
        }

        order.setUpdateTime(DateUtils.getNowDate());

        return toAjax(aidOrderMapper.updateAidOrder(order));
    }

    /**
     * App端查询我的兑换记录
     * 后台新增/删除兑换记录后，App重新进入页面或下拉刷新即可同步
     */
    @GetMapping("/exchange/list/{userId}")
    public AjaxResult exchangeList(@PathVariable("userId") Long userId)
    {
        if (userId == null)
        {
            return AjaxResult.error("用户ID不能为空");
        }

        AidOrder query = new AidOrder();
        query.setUserId(userId);

        List<AidOrder> list = aidOrderMapper.selectAidOrderList(query);

        return AjaxResult.success(list);
    }
}