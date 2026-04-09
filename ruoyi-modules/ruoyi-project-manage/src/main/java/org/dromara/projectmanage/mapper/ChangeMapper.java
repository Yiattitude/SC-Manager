package org.dromara.projectmanage.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;
import org.dromara.projectmanage.domain.ChangeApply;

import java.util.List;

/**
 * 变更Mapper。
 */
@Mapper
public interface ChangeMapper extends BaseMapperPlus<ChangeApply, ChangeApply> {

    List<ChangeApply> selectChangeList(ChangeApply query);
}
