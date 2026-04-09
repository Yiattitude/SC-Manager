package org.dromara.projectmanage.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.web.core.BaseController;
import org.dromara.projectmanage.domain.Project;
import org.dromara.projectmanage.service.IProjectService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 项目管理控制器。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/project")
public class ProjectController extends BaseController {

    private final IProjectService projectService;

    @SaCheckPermission("project_manage:project:list")
    @Log(title = "项目管理", businessType = BusinessType.OTHER)
    @GetMapping("/list")
    public TableDataInfo<Project> list(Project query) {
        return TableDataInfo.build(projectService.selectProjectList(query));
    }

    @SaCheckPermission("project_manage:project:add")
    @Log(title = "项目管理", businessType = BusinessType.INSERT)
    @PostMapping("/create")
    public R<Void> create(@RequestBody Project project) {
        return toAjax(projectService.insertProject(project));
    }

    @SaCheckPermission("project_manage:project:list")
    @GetMapping("/detail")
    public R<Project> detail(@RequestParam Long projectId) {
        return R.ok(projectService.selectProjectById(projectId));
    }

    @SaCheckPermission("project_manage:project:edit")
    @Log(title = "项目管理", businessType = BusinessType.UPDATE)
    @PutMapping("/update")
    public R<Void> update(@RequestBody Project project) {
        return toAjax(projectService.updateProject(project));
    }

    @SaCheckPermission("project_manage:project:remove")
    @Log(title = "项目管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        return toAjax(projectService.deleteProject(id));
    }

    @SaCheckPermission("project_manage:project:edit")
    @PutMapping("/archive/{id}")
    public R<Void> archive(@PathVariable Long id) {
        Project project = new Project();
        project.setId(id);
        project.setStatus(2);
        return toAjax(projectService.updateProject(project));
    }

    @SaCheckPermission("project_manage:project:edit")
    @PutMapping("/cancel/{id}")
    public R<Void> cancel(@PathVariable Long id) {
        Project project = new Project();
        project.setId(id);
        project.setStatus(3);
        return toAjax(projectService.updateProject(project));
    }

    @SaCheckPermission("project_manage:project:list")
    @GetMapping("/member/options")
    public R<java.util.List<java.util.Map<String, Object>>> memberOptions() {
        return R.ok(java.util.Collections.emptyList());
    }
}
