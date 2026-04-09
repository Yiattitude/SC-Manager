package org.dromara.projectmanage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.dromara.projectmanage.domain.DashboardData;
import org.dromara.projectmanage.domain.Task;

import java.util.List;

/**
 * 看板Mapper。
 */
@Mapper
public interface DashboardMapper {

    DashboardData selectCoreMetrics(@Param("projectId") Long projectId);

    List<Task> selectWarningTasks(@Param("projectId") Long projectId);
}
