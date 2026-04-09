package org.dromara.projectmanage.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.projectmanage.domain.WbsNode;
import org.dromara.projectmanage.mapper.WbsMapper;
import org.dromara.projectmanage.service.IWbsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * WBS服务实现。
 */
@RequiredArgsConstructor
@Service
public class WbsServiceImpl implements IWbsService {

    private final WbsMapper wbsMapper;

    @Override
    public List<WbsNode> selectWbsTree(Long projectId) {
        return wbsMapper.selectWbsTree(projectId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertWbsNode(WbsNode node) {
        validNode(node);
        return wbsMapper.insert(node) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWbsNode(WbsNode node) {
        validNode(node);
        return wbsMapper.updateById(node) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteWbsNode(Long id) {
        List<WbsNode> children = wbsMapper.selectList(com.baomidou.mybatisplus.core.toolkit.Wrappers.lambdaQuery(WbsNode.class)
            .eq(WbsNode::getParentId, id));
        if (!children.isEmpty()) {
            throw new ServiceException("请先删除子节点");
        }
        return wbsMapper.deleteById(id) > 0;
    }

    private void validNode(WbsNode node) {
        if (node.getPlanStartTime() != null && node.getPlanEndTime() != null && node.getPlanEndTime().before(node.getPlanStartTime())) {
            throw new ServiceException("节点结束时间不能早于开始时间");
        }
    }
}
