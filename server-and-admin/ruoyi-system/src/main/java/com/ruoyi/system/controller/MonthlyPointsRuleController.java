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
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.MonthlyPointsRule;
import com.ruoyi.system.service.IMonthlyPointsRuleService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.quartz.task.UserPointsTask;

/**
 * 按时积分发放Controller
 *
 * @author ruoyi
 * @date 2026-05-14
 */
@RestController
@RequestMapping("/system/rule")
public class MonthlyPointsRuleController extends BaseController
{
    @Autowired
    private IMonthlyPointsRuleService monthlyPointsRuleService;

    @Autowired
    private UserPointsTask userPointsTask;

    /**
     * 查询按时积分发放列表
     */
    @PreAuthorize("@ss.hasPermi('system:rule:list')")
    @GetMapping("/list")
    public TableDataInfo list(MonthlyPointsRule monthlyPointsRule)
    {
        startPage();
        List<MonthlyPointsRule> list = monthlyPointsRuleService.selectMonthlyPointsRuleList(monthlyPointsRule);
        return getDataTable(list);
    }

    /**
     * 导出按时积分发放列表
     */
    @Log(title = "按时积分发放", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MonthlyPointsRule monthlyPointsRule)
    {
        List<MonthlyPointsRule> list = monthlyPointsRuleService.selectMonthlyPointsRuleList(monthlyPointsRule);
        ExcelUtil<MonthlyPointsRule> util = new ExcelUtil<MonthlyPointsRule>(MonthlyPointsRule.class);
        util.exportExcel(response, list, "按时积分发放数据");
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<MonthlyPointsRule> util = new ExcelUtil<MonthlyPointsRule>(MonthlyPointsRule.class);
        util.importTemplateExcel(response, "按时积分发放数据");
    }

    /**
     * 导入按时积分发放名单
     *
     * immediate = true 时，导入完成后立即执行一次每月积分发放
     */
    @PreAuthorize("@ss.hasPermi('system:rule:import')")
    @Log(title = "按时积分发放", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, Boolean immediate) throws Exception
    {
        ExcelUtil<MonthlyPointsRule> util = new ExcelUtil<MonthlyPointsRule>(MonthlyPointsRule.class);
        List<MonthlyPointsRule> ruleList = util.importExcel(file.getInputStream());

        if (ruleList == null || ruleList.size() == 0)
        {
            return AjaxResult.error("导入数据不能为空");
        }

        int successNum = 0;

        for (MonthlyPointsRule rule : ruleList)
        {
            if (rule == null)
            {
                continue;
            }

            if (rule.getUserId() == null)
            {
                continue;
            }

            if (rule.getPoints() == null)
            {
                continue;
            }

            if (rule.getPoints().compareTo(java.math.BigDecimal.ZERO) <= 0)
            {
                continue;
            }

            // 若依自带 sys_normal_disable 字典一般是：0正常，1停用
            if (rule.getStatus() == null || "".equals(rule.getStatus()))
            {
                rule.setStatus("0");
            }

            monthlyPointsRuleService.insertMonthlyPointsRule(rule);
            successNum++;
        }

        if (successNum == 0)
        {
            return AjaxResult.error("导入失败，没有有效数据");
        }

        String message = "导入成功，共导入 " + successNum + " 条数据";

        // 勾选“导入后立即发放积分”时，马上执行一次每月积分发放
        if (Boolean.TRUE.equals(immediate))
        {
            userPointsTask.monthlyGivePoints();
            message = message + "，并已立即发放积分一次";
        }

        return AjaxResult.success(message);
    }

    /**
     * 获取按时积分发放详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:rule:query')")
    @GetMapping(value = "/{ruleId}")
    public AjaxResult getInfo(@PathVariable("ruleId") Long ruleId)
    {
        return success(monthlyPointsRuleService.selectMonthlyPointsRuleByRuleId(ruleId));
    }

    /**
     * 新增按时积分发放
     */
    @PreAuthorize("@ss.hasPermi('system:rule:add')")
    @Log(title = "按时积分发放", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MonthlyPointsRule monthlyPointsRule)
    {
        return toAjax(monthlyPointsRuleService.insertMonthlyPointsRule(monthlyPointsRule));
    }

    /**
     * 修改按时积分发放
     */
    @PreAuthorize("@ss.hasPermi('system:rule:edit')")
    @Log(title = "按时积分发放", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MonthlyPointsRule monthlyPointsRule)
    {
        return toAjax(monthlyPointsRuleService.updateMonthlyPointsRule(monthlyPointsRule));
    }

    /**
     * 删除按时积分发放
     */
    @PreAuthorize("@ss.hasPermi('system:rule:remove')")
    @Log(title = "按时积分发放", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ruleIds}")
    public AjaxResult remove(@PathVariable Long[] ruleIds)
    {
        return toAjax(monthlyPointsRuleService.deleteMonthlyPointsRuleByRuleIds(ruleIds));
    }
}