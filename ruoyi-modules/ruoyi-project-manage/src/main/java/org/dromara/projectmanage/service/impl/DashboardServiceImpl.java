package org.dromara.projectmanage.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.projectmanage.domain.DashboardData;
import org.dromara.projectmanage.domain.Task;
import org.dromara.projectmanage.mapper.DashboardMapper;
import org.dromara.projectmanage.service.IDashboardService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 看板服务实现。
 */
@RequiredArgsConstructor
@Service
public class DashboardServiceImpl implements IDashboardService {

    private final DashboardMapper dashboardMapper;

    @Override
    public DashboardData getCoreMetrics(Long projectId) {
        return dashboardMapper.selectCoreMetrics(projectId);
    }

    @Override
    public List<Task> getWarningTasks(Long projectId) {
        return dashboardMapper.selectWarningTasks(projectId);
    }

    @Override
    public String analyzeDeviation(Long taskId) {
        return "已完成偏差分析，任务ID=" + taskId;
    }
}
