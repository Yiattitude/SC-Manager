package org.dromara.projectmanage.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.projectmanage.domain.Project;
import org.dromara.projectmanage.mapper.ProjectMapper;
import org.dromara.projectmanage.service.IProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 项目服务实现。
 */
@RequiredArgsConstructor
@Service
public class ProjectServiceImpl implements IProjectService {

    private final ProjectMapper projectMapper;

    @Override
    public List<Project> selectProjectList(Project query) {
        return projectMapper.selectProjectList(query);
    }

    @Override
    public Project selectProjectById(Long id) {
        return projectMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertProject(Project project) {
        validBeforeSave(project, null);
        return projectMapper.insert(project) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProject(Project project) {
        if (project.getId() == null) {
            throw new ServiceException("项目ID不能为空");
        }
        validBeforeSave(project, project.getId());
        return projectMapper.updateById(project) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProject(Long id) {
        return projectMapper.deleteById(id) > 0;
    }

    private void validBeforeSave(Project project, Long selfId) {
        if (project.getStartTime() != null && project.getEndTime() != null && project.getEndTime().before(project.getStartTime())) {
            throw new ServiceException("项目截止时间不能早于开始时间");
        }
        Project exists = projectMapper.selectProjectByCode(project.getProjectCode());
        if (exists != null && (selfId == null || !selfId.equals(exists.getId()))) {
            throw new ServiceException("项目编号已存在");
        }
        if (project.getStartTime() == null) {
            project.setStartTime(new Date());
        }
    }
}
