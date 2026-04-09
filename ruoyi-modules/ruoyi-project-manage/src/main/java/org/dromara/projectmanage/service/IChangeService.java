package org.dromara.projectmanage.service;

import org.dromara.projectmanage.domain.ChangeApply;

import java.util.List;

public interface IChangeService {

    boolean applyChange(ChangeApply apply);

    boolean approveChange(ChangeApply apply);

    List<ChangeApply> selectChangeList(ChangeApply query);

    boolean deleteChange(Long id);
}
