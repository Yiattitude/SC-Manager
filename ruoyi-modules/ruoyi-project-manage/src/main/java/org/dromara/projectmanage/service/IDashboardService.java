package org.dromara.projectmanage.service;

import org.dromara.projectmanage.domain.DashboardData;
import org.dromara.projectmanage.domain.Task;

import java.util.List;

public interface IDashboardService {

    DashboardData getCoreMetrics(Long projectId);

    List<Task> getWarningTasks(Long projectId);

    String analyzeDeviation(Long taskId);
}
