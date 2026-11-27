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
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.CommunityActivitySignup;
import com.ruoyi.system.service.ICommunityActivitySignupService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 活动报名Controller
 *
 * @author zhimo
 * @date 2026-05-09
 */
@RestController
@RequestMapping("/system/signup")
public class CommunityActivitySignupController extends BaseController
{
    @Autowired
    private ICommunityActivitySignupService communityActivitySignupService;

    /**
     * 查询活动报名列表
     * 后台管理端使用
     */
    @PreAuthorize("@ss.hasPermi('system:signup:list')")
    @GetMapping("/list")
    public TableDataInfo list(CommunityActivitySignup communityActivitySignup)
    {
        startPage();
        List<CommunityActivitySignup> list = communityActivitySignupService.selectCommunityActivitySignupList(communityActivitySignup);
        return getDataTable(list);
    }

    /**
     * App端查询我的报名记录
     *
     * 根据 userId 查询当前用户报名过的活动
     */
    @GetMapping("/app/list/{userId}")
    public TableDataInfo appList(@PathVariable("userId") Long userId)
    {
        startPage();

        CommunityActivitySignup query = new CommunityActivitySignup();
        query.setUserId(userId);

        List<CommunityActivitySignup> list = communityActivitySignupService.selectCommunityActivitySignupList(query);

        return getDataTable(list);
    }

    /**
     * 导出活动报名列表
     */
    @PreAuthorize("@ss.hasPermi('system:signup:export')")
    @Log(title = "活动报名", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CommunityActivitySignup communityActivitySignup)
    {
        List<CommunityActivitySignup> list = communityActivitySignupService.selectCommunityActivitySignupList(communityActivitySignup);
        ExcelUtil<CommunityActivitySignup> util = new ExcelUtil<CommunityActivitySignup>(CommunityActivitySignup.class);
        util.exportExcel(response, list, "活动报名数据");
    }

    /**
     * 获取活动报名详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:signup:query')")
    @GetMapping(value = "/{signupId}")
    public AjaxResult getInfo(@PathVariable("signupId") Long signupId)
    {
        return success(communityActivitySignupService.selectCommunityActivitySignupBySignupId(signupId));
    }

    /**
     * 新增活动报名
     */
    @PreAuthorize("@ss.hasPermi('system:signup:add')")
    @Log(title = "活动报名", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CommunityActivitySignup communityActivitySignup)
    {
        return toAjax(communityActivitySignupService.insertCommunityActivitySignup(communityActivitySignup));
    }

    /**
     * 修改活动报名
     */
    @PreAuthorize("@ss.hasPermi('system:signup:edit')")
    @Log(title = "活动报名", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CommunityActivitySignup communityActivitySignup)
    {
        return toAjax(communityActivitySignupService.updateCommunityActivitySignup(communityActivitySignup));
    }

    /**
     * 删除活动报名
     */
    @PreAuthorize("@ss.hasPermi('system:signup:remove')")
    @Log(title = "活动报名", businessType = BusinessType.DELETE)
    @DeleteMapping("/{signupIds}")
    public AjaxResult remove(@PathVariable Long[] signupIds)
    {
        return toAjax(communityActivitySignupService.deleteCommunityActivitySignupBySignupIds(signupIds));
    }
}