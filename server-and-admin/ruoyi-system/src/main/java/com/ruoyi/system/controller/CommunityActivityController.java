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
import com.ruoyi.system.domain.CommunityActivity;
import com.ruoyi.system.service.ICommunityActivityService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 社区活动Controller
 * 
 * @author zhimo
 * @date 2026-05-09
 */
@RestController
@RequestMapping("/system/activity")
public class CommunityActivityController extends BaseController
{
    @Autowired
    private ICommunityActivityService communityActivityService;

    /**
     * 查询社区活动列表
     */
    @PreAuthorize("@ss.hasPermi('system:activity:list')")
    @GetMapping("/list")
    public TableDataInfo list(CommunityActivity communityActivity)
    {
        startPage();
        List<CommunityActivity> list = communityActivityService.selectCommunityActivityList(communityActivity);
        return getDataTable(list);
    }

    /**
     * 导出社区活动列表
     */
    @PreAuthorize("@ss.hasPermi('system:activity:export')")
    @Log(title = "社区活动", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CommunityActivity communityActivity)
    {
        List<CommunityActivity> list = communityActivityService.selectCommunityActivityList(communityActivity);
        ExcelUtil<CommunityActivity> util = new ExcelUtil<CommunityActivity>(CommunityActivity.class);
        util.exportExcel(response, list, "社区活动数据");
    }

    /**
     * 获取社区活动详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:activity:query')")
    @GetMapping(value = "/{activityId}")
    public AjaxResult getInfo(@PathVariable("activityId") Long activityId)
    {
        return success(communityActivityService.selectCommunityActivityByActivityId(activityId));
    }

    /**
     * 新增社区活动
     */
    @PreAuthorize("@ss.hasPermi('system:activity:add')")
    @Log(title = "社区活动", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CommunityActivity communityActivity)
    {
        return toAjax(communityActivityService.insertCommunityActivity(communityActivity));
    }

    /**
     * 修改社区活动
     */
    @PreAuthorize("@ss.hasPermi('system:activity:edit')")
    @Log(title = "社区活动", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CommunityActivity communityActivity)
    {
        return toAjax(communityActivityService.updateCommunityActivity(communityActivity));
    }

    /**
     * 删除社区活动
     */
    @PreAuthorize("@ss.hasPermi('system:activity:remove')")
    @Log(title = "社区活动", businessType = BusinessType.DELETE)
	@DeleteMapping("/{activityIds}")
    public AjaxResult remove(@PathVariable Long[] activityIds)
    {
        return toAjax(communityActivityService.deleteCommunityActivityByActivityIds(activityIds));
    }
}
