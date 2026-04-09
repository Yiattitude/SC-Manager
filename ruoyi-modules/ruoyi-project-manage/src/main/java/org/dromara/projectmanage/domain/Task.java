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
 * 任务对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_task")
public class Task extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId("id")
    private Long id;

    private Long projectId;

    private Long wbsNodeId;

    private String taskName;

    private Date planStartTime;

    private Date planEndTime;

    private Date actualStartTime;

    private Date actualEndTime;

    private Integer progress;

    private Integer status;

    private Long leaderId;

    private String progressDesc;

    @TableLogic
    private Integer delFlag;
}
