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
 * WBS节点对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_wbs_node")
public class WbsNode extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId("id")
    private Long id;

    private Long projectId;

    private String wbsCode;

    private String nodeName;

    private Long parentId;

    private Date planStartTime;

    private Date planEndTime;

    private Long leaderId;

    private Integer nodeType;

    @TableLogic
    private Integer delFlag;
}
