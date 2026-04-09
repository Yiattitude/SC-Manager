package org.dromara.projectmanage.service;

import org.dromara.projectmanage.domain.Project;

import java.util.List;

public interface IProjectService {

    List<Project> selectProjectList(Project query);

    Project selectProjectById(Long id);

    boolean insertProject(Project project);

    boolean updateProject(Project project);

    boolean deleteProject(Long id);
}
