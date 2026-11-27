package com.ruoyi.system.controller;

import java.util.List;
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
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.SupermarketItem;
import com.ruoyi.system.service.ISupermarketItemService;
import com.ruoyi.system.service.ISysUserService;

/**
 * 物品管理Controller
 *
 * @author ruoyi
 * @date 2026-05-06
 */
@RestController
@RequestMapping("/system/item")
public class SupermarketItemController extends BaseController
{
    @Autowired
    private ISupermarketItemService supermarketItemService;

    @Autowired
    private ISysUserService sysUserService;

    /**
     * 查询物品管理列表
     * 后台管理端使用：可以看到全部物品，包括未上架和已上架
     */
    @PreAuthorize("@ss.hasPermi('system:item:list')")
    @GetMapping("/list")
    public TableDataInfo list(SupermarketItem supermarketItem)
    {
        startPage();
        List<SupermarketItem> list = supermarketItemService.selectSupermarketItemList(supermarketItem);
        return getDataTable(list);
    }

    /**
     * App端查询物品列表
     *
     * App只显示：
     * 1. 已上架物品
     * 2. 所属社区为空的公共物资
     * 3. 所属社区等于当前用户所在社区的物资
     */
    /**
     * App端查询物品列表
     * App只显示：已上架 + 兑换物资 + 当前用户所在社区/全部社区物资
     */
    @GetMapping("/app/list")
    public TableDataInfo appList(SupermarketItem supermarketItem)
    {
        startPage();

        String communityName = getCurrentUserCommunityName();

        supermarketItem.setStatus("1");

        // 只显示兑换物资，不显示慰问专用
        supermarketItem.setSpecialForCare("0");

        // 当前用户所在社区，用于过滤：全部社区 + 当前社区
        supermarketItem.setCommunityName(communityName);

        List<SupermarketItem> list = supermarketItemService.selectAppSupermarketItemList(supermarketItem);

        return getDataTable(list);
    }

    /**
     * App端获取物品详情
     *
     * App只能查看：
     * 1. 已上架物品
     * 2. 所属社区为空的公共物资
     * 3. 所属社区等于当前用户所在社区的物资
     */
    @GetMapping("/app/{itemId}")
    public AjaxResult appGetInfo(@PathVariable("itemId") Long itemId)
    {
        SupermarketItem item = supermarketItemService.selectSupermarketItemByItemId(itemId);

        if (item == null)
        {
            return error("物品不存在");
        }

        if (!"1".equals(item.getStatus()))
        {
            return error("该物品未上架");
        }

        String userCommunityName = getCurrentUserCommunityName();
        String itemCommunityName = item.getCommunityName();

        if (!canViewItem(userCommunityName, itemCommunityName))
        {
            return error("该物品不属于你的社区，无法查看");
        }

        return success(item);
    }

    /**
     * 导出物品管理列表
     */
    @PreAuthorize("@ss.hasPermi('system:item:export')")
    @Log(title = "物品管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SupermarketItem supermarketItem)
    {
        List<SupermarketItem> list = supermarketItemService.selectSupermarketItemList(supermarketItem);
        ExcelUtil<SupermarketItem> util = new ExcelUtil<SupermarketItem>(SupermarketItem.class);
        util.exportExcel(response, list, "物品管理数据");
    }

    /**
     * 获取物品管理详细信息
     * 后台管理端使用：可以查看全部物品详情，包括未上架
     */
    @PreAuthorize("@ss.hasPermi('system:item:query')")
    @GetMapping(value = "/{itemId}")
    public AjaxResult getInfo(@PathVariable("itemId") Long itemId)
    {
        return success(supermarketItemService.selectSupermarketItemByItemId(itemId));
    }

    /**
     * 新增物品管理
     */
    @PreAuthorize("@ss.hasPermi('system:item:add')")
    @Log(title = "物品管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SupermarketItem supermarketItem)
    {
        return toAjax(supermarketItemService.insertSupermarketItem(supermarketItem));
    }

    /**
     * 修改物品管理
     */
    @PreAuthorize("@ss.hasPermi('system:item:edit')")
    @Log(title = "物品管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SupermarketItem supermarketItem)
    {
        return toAjax(supermarketItemService.updateSupermarketItem(supermarketItem));
    }

    /**
     * 删除物品管理
     */
    @PreAuthorize("@ss.hasPermi('system:item:remove')")
    @Log(title = "物品管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{itemIds}")
    public AjaxResult remove(@PathVariable Long[] itemIds)
    {
        return toAjax(supermarketItemService.deleteSupermarketItemByItemIds(itemIds));
    }

    /**
     * 获取当前登录用户所在社区
     */
    private String getCurrentUserCommunityName()
    {
        Long userId = SecurityUtils.getUserId();

        if (userId == null)
        {
            return "";
        }

        SysUser user = sysUserService.selectUserById(userId);

        if (user == null || user.getCommunityName() == null)
        {
            return "";
        }

        return user.getCommunityName().trim();
    }

    /**
     * 判断当前用户是否可以查看该物品
     *
     * 规则：
     * 1. 物品所属社区为空：所有用户都可以看
     * 2. 物品所属社区 = 当前用户所在社区：可以看
     * 3. 其他情况：不能看
     */
    private boolean canViewItem(String userCommunityName, String itemCommunityName)
    {
        if (itemCommunityName == null || "".equals(itemCommunityName.trim()))
        {
            return true;
        }

        if (userCommunityName == null || "".equals(userCommunityName.trim()))
        {
            return false;
        }

        return itemCommunityName.trim().equals(userCommunityName.trim());
    }
}