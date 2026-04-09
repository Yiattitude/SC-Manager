package org.dromara.projectmanage.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.io.Serial;
import java.util.Date;

/**
 * 项目对象。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_project")
public class Project extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId("id")
    private Long id;

    /** 前端字段名: name */
    @JsonProperty("name")
    private String projectName;

    /** 前端字段名: code */
    @JsonProperty("code")
    private String projectCode;

    /** 前端字段名: principal */
    @JsonProperty("principal")
    private Long leaderId;

    private Date startTime;

    private Date endTime;

    /** 前端字段名: memberList */
    @JsonProperty("memberList")
    private String projectMembers;

    private Integer status;

    @TableLogic
    private Integer delFlag;
}
