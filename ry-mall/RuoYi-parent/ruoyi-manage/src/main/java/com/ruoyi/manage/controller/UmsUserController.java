package com.ruoyi.manage.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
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
import com.ruoyi.manage.domain.UmsUser;
import com.ruoyi.manage.service.IUmsUserService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户信息Controller
 * 
 * @author jkn
 * @date 2026-01-20
 */
@RestController
@RequestMapping("/manage/ums_user")
public class UmsUserController extends BaseController
{
    @Autowired
    private IUmsUserService umsUserService;

    /**
     * 查询用户信息列表
     */
    @PreAuthorize("@ss.hasPermi('manage:ums_user:list')")
    @GetMapping("/list")
    public TableDataInfo list(UmsUser umsUser)
    {
        startPage();
        List<UmsUser> list = umsUserService.selectUmsUserList(umsUser);
        return getDataTable(list);
    }

    /**
     * 导出用户信息列表
     */
    @PreAuthorize("@ss.hasPermi('manage:ums_user:export')")
    @Log(title = "用户信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UmsUser umsUser)
    {
        List<UmsUser> list = umsUserService.selectUmsUserList(umsUser);
        ExcelUtil<UmsUser> util = new ExcelUtil<UmsUser>(UmsUser.class);
        util.exportExcel(response, list, "用户信息数据");
    }

    /**
     * 获取用户信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('manage:ums_user:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(umsUserService.selectUmsUserById(id));
    }

    /**
     * 新增用户信息
     */
    @PreAuthorize("@ss.hasPermi('manage:ums_user:add')")
    @Log(title = "用户信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UmsUser umsUser)
    {
        return toAjax(umsUserService.insertUmsUser(umsUser));
    }

    /**
     * 修改用户信息
     */
    @PreAuthorize("@ss.hasPermi('manage:ums_user:edit')")
    @Log(title = "用户信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UmsUser umsUser)
    {
        return toAjax(umsUserService.updateUmsUser(umsUser));
    }

    /**
     * 删除用户信息
     */
    @PreAuthorize("@ss.hasPermi('manage:ums_user:remove')")
    @Log(title = "用户信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(umsUserService.deleteUmsUserByIds(ids));
    }
    
    /**
     * 重置用户密码
     */
    @PreAuthorize("@ss.hasPermi('manage:ums_user:resetPwd')")
    @Log(title = "用户信息", businessType = BusinessType.UPDATE)
	@PutMapping("/resetPwd/{id}")
    public AjaxResult resetPwd(@PathVariable Long id)
    {
        return toAjax(umsUserService.resetPwd(id));
    }
}
