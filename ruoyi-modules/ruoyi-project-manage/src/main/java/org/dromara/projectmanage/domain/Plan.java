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
 * 滚动计划对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_rolling_plan")
public class Plan extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId("id")
    private Long id;

    private Long projectId;

    private Long milestoneId;

    private Integer year;

    private String eventName;

    private Date planCompleteTime;

    private Long leaderId;

    private String version;

    private Integer status;

    @TableLogic
    private Integer delFlag;
}
