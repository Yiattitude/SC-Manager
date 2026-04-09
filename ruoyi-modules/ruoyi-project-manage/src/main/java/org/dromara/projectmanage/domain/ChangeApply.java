package org.dromara.projectmanage.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;

/**
 * 变更申请对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_change_apply")
public class ChangeApply extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId("id")
    private Long id;

    private Long projectId;

    private Long taskId;

    private Integer changeType;

    private String changeReason;

    private String beforeChange;

    private String afterChange;

    private String influenceScope;

    private String influenceDesc;

    private Integer approvalStage;

    private Long approverId;

    private String approvalOpinion;

    private String rejectReason;

    private Long ccId;

    @TableLogic
    private Integer delFlag;
}
