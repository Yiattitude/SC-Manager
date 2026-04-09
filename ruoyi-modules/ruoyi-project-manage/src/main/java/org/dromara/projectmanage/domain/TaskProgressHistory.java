package org.dromara.projectmanage.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.util.Date;

/**
 * 任务进度历史对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_task_progress_history")
public class TaskProgressHistory extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId("id")
    private Long id;

    private Long taskId;

    private Integer progress;

    private String progressDesc;

    private Date updateTime;

    private Long updateBy;

    @TableLogic
    private Integer delFlag;
}
