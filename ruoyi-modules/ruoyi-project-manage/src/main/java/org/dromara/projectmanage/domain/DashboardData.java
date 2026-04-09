package org.dromara.projectmanage.domain;

import lombok.Data;

/**
 * 看板统计对象。
 */
@Data
public class DashboardData {

    private Integer totalProjects;

    private Integer completedTasks;

    private Integer delayedTasks;

    private Integer overallProgress;
}
