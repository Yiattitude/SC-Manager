package org.dromara.projectmanage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.projectmanage.domain.Project;

import java.util.List;

/**
 * 项目Mapper。
 */
@Mapper
public interface ProjectMapper extends BaseMapperPlus<Project, Project> {

    List<Project> selectProjectList(Project query);

    Project selectProjectByCode(@Param("projectCode") String projectCode);
}
