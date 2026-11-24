package com.tonghua.community.module.notify.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.notify.api.dto.MsgInfoQueryReq;
import com.tonghua.community.module.notify.api.dto.MsgInfoSaveReq;
import com.tonghua.community.module.notify.api.dto.MsgInfoVO;
import com.tonghua.community.module.notify.api.dto.PersonalMsgReq;
import com.tonghua.community.module.notify.entity.MsgInfo;
import com.tonghua.community.module.notify.entity.MsgInfoReceiver;
import com.tonghua.community.module.notify.mapper.MsgInfoMapper;
import com.tonghua.community.module.notify.mapper.MsgInfoReceiverMapper;
import com.tonghua.community.module.notify.service.MsgInfoService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class MsgInfoServiceImpl implements MsgInfoService {

    private static final String TYPE_NOTICE = "NOTICE";
    private static final String TYPE_MESSAGE = "MESSAGE";
    private static final String SCOPE_ALL = "ALL";
    private static final String SCOPE_COMMUNITY = "COMMUNITY";
    private static final String SCOPE_USERS = "USERS";
    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final String STATUS_REVOKED = "REVOKED";

    private final MsgInfoMapper mapper;
    private final MsgInfoReceiverMapper receiverMapper;

    @Override
    public PageResult<MsgInfoVO> adminPage(MsgInfoQueryReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<MsgInfo> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(req.getTitle()), MsgInfo::getTitle, req.getTitle());
        lqw.eq(StringUtils.isNotBlank(req.getMsgType()), MsgInfo::getMsgType, req.getMsgType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), MsgInfo::getStatus, req.getStatus());
        lqw.eq(StringUtils.isNotBlank(req.getScopeType()), MsgInfo::getScopeType, req.getScopeType());
        lqw.orderByDesc(MsgInfo::getId);
        Page<MsgInfoVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public MsgInfoVO adminDetail(Long id) {
        MsgInfoVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.MSG_NOT_FOUND.exception();
        }
        if (SCOPE_USERS.equals(vo.getScopeType())) {
            vo.setAccountIds(receiverMapper.selectList(Wrappers.<MsgInfoReceiver>lambdaQuery()
                    .eq(MsgInfoReceiver::getMessageId, id))
                .stream().map(MsgInfoReceiver::getAccountId).toList());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(MsgInfoSaveReq req) {
        validate(req);
        MsgInfo entity = MapstructUtils.convert(req, MsgInfo.class);
        entity.setId(null);
        entity.setStatus(STATUS_DRAFT);
        entity.setImportantFlag(normalizeFlag(req.getImportantFlag()));
        entity.setTopFlag(normalizeFlag(req.getTopFlag()));
        mapper.insert(entity);
        syncReceivers(entity.getId(), req.getScopeType(), req.getAccountIds());
        if (Boolean.TRUE.equals(req.getPublish())) {
            publishEntity(entity);
        } else if (entity.getImportantFlag() == 1) {
            clearImportantSameScope(entity);
        }
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MsgInfoSaveReq req) {
        if (req.getId() == null) {
            throw new ServiceException("消息ID不能为空");
        }
        MsgInfo db = requireEntity(req.getId());
        if (!STATUS_DRAFT.equals(db.getStatus()) && !STATUS_PENDING.equals(db.getStatus())) {
            throw new ServiceException("仅草稿或待发布状态的消息可编辑");
        }
        validate(req);
        MsgInfo entity = MapstructUtils.convert(req, MsgInfo.class);
        entity.setStatus(db.getStatus());
        entity.setPublishTime(db.getPublishTime());
        entity.setImportantFlag(normalizeFlag(req.getImportantFlag()));
        entity.setTopFlag(normalizeFlag(req.getTopFlag()));
        mapper.updateById(entity);
        syncReceivers(db.getId(), req.getScopeType(), req.getAccountIds());
        if (Boolean.TRUE.equals(req.getPublish())) {
            publishEntity(requireEntity(db.getId()));
        } else if (STATUS_PENDING.equals(db.getStatus())) {
            // 待发布状态下重新保存：定时时间被改为立即或未来时间，需要重算状态
            MsgInfo latest = requireEntity(db.getId());
            if (latest.getSendTime() == null || !latest.getSendTime().isAfter(LocalDateTime.now())) {
                publishNow(latest);
            }
        }
        if (entity.getImportantFlag() == 1) {
            clearImportantSameScope(requireEntity(db.getId()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id) {
        MsgInfo entity = requireEntity(id);
        if (!STATUS_DRAFT.equals(entity.getStatus()) && !STATUS_PENDING.equals(entity.getStatus())) {
            throw new ServiceException("仅草稿或待发布状态的消息可发布");
        }
        publishEntity(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revoke(Long id) {
        MsgInfo entity = requireEntity(id);
        if (!STATUS_PENDING.equals(entity.getStatus()) && !STATUS_PUBLISHED.equals(entity.getStatus())) {
            throw new ServiceException("仅待发布或已发布状态的消息可撤回");
        }
        mapper.update(null, Wrappers.<MsgInfo>lambdaUpdate()
            .set(MsgInfo::getStatus, STATUS_REVOKED)
            .set(MsgInfo::getImportantFlag, 0)
            .eq(MsgInfo::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void top(Long id, Integer flag) {
        requireEntity(id);
        mapper.update(null, Wrappers.<MsgInfo>lambdaUpdate()
            .set(MsgInfo::getTopFlag, normalizeFlag(flag))
            .eq(MsgInfo::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void important(Long id, Integer flag) {
        MsgInfo entity = requireEntity(id);
        int target = normalizeFlag(flag);
        if (target == 1) {
            if (SCOPE_USERS.equals(entity.getScopeType())) {
                throw new ServiceException("指定居民的消息不支持设为重要信息");
            }
            if (STATUS_REVOKED.equals(entity.getStatus())) {
                throw new ServiceException("已撤回的消息不能设为重要信息");
            }
            clearImportantSameScope(entity);
        }
        mapper.update(null, Wrappers.<MsgInfo>lambdaUpdate()
            .set(MsgInfo::getImportantFlag, target)
            .eq(MsgInfo::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) {
        for (Long id : ids) {
            MsgInfo entity = requireEntity(id);
            if (!STATUS_DRAFT.equals(entity.getStatus()) && !STATUS_REVOKED.equals(entity.getStatus())) {
                throw new ServiceException("仅草稿或已撤回状态的消息可删除");
            }
            mapper.deleteById(id);
            receiverMapper.physicalDeleteByMessageId(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishDue() {
        List<MsgInfo> dueList = mapper.selectList(Wrappers.<MsgInfo>lambdaQuery()
            .eq(MsgInfo::getStatus, STATUS_PENDING)
            .le(MsgInfo::getSendTime, LocalDateTime.now()));
        for (MsgInfo entity : dueList) {
            publishNow(entity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long sendPersonal(PersonalMsgReq req) {
        String dedupeKey = req.getEventCode() + ":" + (req.getBizId() == null ? "0" : req.getBizId())
            + ":" + req.getAccountId();
        MsgInfo existing = mapper.selectOne(Wrappers.<MsgInfo>lambdaQuery()
            .eq(MsgInfo::getDedupeKey, dedupeKey)
            .last("limit 1"));
        if (existing != null) {
            return existing.getId();
        }
        MsgInfo entity = new MsgInfo();
        entity.setMsgType(TYPE_MESSAGE);
        entity.setTitle(req.getTitle());
        entity.setContent(req.getContent());
        entity.setScopeType(SCOPE_USERS);
        entity.setImportantFlag(0);
        entity.setTopFlag(0);
        entity.setStatus(STATUS_PUBLISHED);
        entity.setPublishTime(LocalDateTime.now());
        entity.setBizType(req.getBizType());
        entity.setBizId(req.getBizId());
        entity.setJumpUrl(req.getJumpUrl());
        entity.setDedupeKey(dedupeKey);
        mapper.insert(entity);
        insertReceiver(entity.getId(), req.getAccountId(), 0, null);
        return entity.getId();
    }

    @Override
    public PageResult<MsgInfoVO> userPage(Long accountId, Long communityId, String msgType, PageQuery pageQuery) {
        Page<MsgInfoVO> page = mapper.selectUserPage(pageQuery.build(), accountId, communityId, msgType);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public long unread(Long accountId, Long communityId) {
        Long count = mapper.selectUnreadCount(accountId, communityId);
        return count == null ? 0L : count;
    }

    @Override
    public MsgInfoVO importantForUser(Long communityId) {
        MsgInfo entity = mapper.selectImportant(communityId);
        return entity == null ? null : MapstructUtils.convert(entity, MsgInfoVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MsgInfoVO userDetail(Long id, Long accountId, Long communityId) {
        MsgInfo entity = mapper.selectById(id);
        if (entity == null || !STATUS_PUBLISHED.equals(entity.getStatus())) {
            throw ErrorCode.MSG_NOT_FOUND.exception();
        }
        MsgInfoReceiver receiver = receiverMapper.selectOne(Wrappers.<MsgInfoReceiver>lambdaQuery()
            .eq(MsgInfoReceiver::getMessageId, id)
            .eq(MsgInfoReceiver::getAccountId, accountId)
            .last("limit 1"));
        boolean visible = switch (entity.getScopeType()) {
            case SCOPE_ALL -> true;
            case SCOPE_COMMUNITY -> entity.getCommunityId() != null
                && entity.getCommunityId().equals(communityId);
            case SCOPE_USERS -> receiver != null;
            default -> false;
        };
        if (!visible) {
            throw ErrorCode.MSG_NOT_FOUND.exception();
        }
        if (receiver == null) {
            insertReceiver(id, accountId, 1, LocalDateTime.now());
        } else if (receiver.getReadFlag() == null || receiver.getReadFlag() == 0) {
            receiverMapper.update(null, Wrappers.<MsgInfoReceiver>lambdaUpdate()
                .set(MsgInfoReceiver::getReadFlag, 1)
                .set(MsgInfoReceiver::getReadAt, LocalDateTime.now())
                .eq(MsgInfoReceiver::getId, receiver.getId()));
        }
        MsgInfoVO vo = MapstructUtils.convert(entity, MsgInfoVO.class);
        vo.setReadFlag(1);
        return vo;
    }

    /**
     * 发布流程：定时时间在未来进入待发布，否则立即发布。
     */
    private void publishEntity(MsgInfo entity) {
        if (entity.getSendTime() != null && entity.getSendTime().isAfter(LocalDateTime.now())) {
            mapper.update(null, Wrappers.<MsgInfo>lambdaUpdate()
                .set(MsgInfo::getStatus, STATUS_PENDING)
                .eq(MsgInfo::getId, entity.getId()));
            if (entity.getImportantFlag() != null && entity.getImportantFlag() == 1) {
                clearImportantSameScope(entity);
            }
            return;
        }
        publishNow(entity);
    }

    /**
     * 立即发布。
     */
    private void publishNow(MsgInfo entity) {
        if (entity.getImportantFlag() != null && entity.getImportantFlag() == 1) {
            clearImportantSameScope(entity);
        }
        mapper.update(null, Wrappers.<MsgInfo>lambdaUpdate()
            .set(MsgInfo::getStatus, STATUS_PUBLISHED)
            .set(MsgInfo::getPublishTime, LocalDateTime.now())
            .eq(MsgInfo::getId, entity.getId()));
    }

    /**
     * 取消同范围内其他重要信息：全员范围全局唯一，社区范围按社区唯一。
     */
    private void clearImportantSameScope(MsgInfo entity) {
        mapper.update(null, Wrappers.<MsgInfo>lambdaUpdate()
            .set(MsgInfo::getImportantFlag, 0)
            .eq(MsgInfo::getImportantFlag, 1)
            .ne(MsgInfo::getId, entity.getId())
            .eq(MsgInfo::getScopeType, entity.getScopeType())
            .eq(SCOPE_COMMUNITY.equals(entity.getScopeType()), MsgInfo::getCommunityId, entity.getCommunityId()));
    }

    /**
     * 保存参数校验。
     */
    private void validate(MsgInfoSaveReq req) {
        if (!TYPE_NOTICE.equals(req.getMsgType()) && !TYPE_MESSAGE.equals(req.getMsgType())) {
            throw new ServiceException("信息类型不合法");
        }
        switch (req.getScopeType()) {
            case SCOPE_ALL -> req.setCommunityId(null);
            case SCOPE_COMMUNITY -> {
                if (req.getCommunityId() == null) {
                    throw new ServiceException("请选择社区");
                }
            }
            case SCOPE_USERS -> {
                if (req.getAccountIds() == null || req.getAccountIds().isEmpty()) {
                    throw new ServiceException("请选择接收居民");
                }
                if (normalizeFlag(req.getImportantFlag()) == 1) {
                    throw new ServiceException("指定居民的消息不支持设为重要信息");
                }
            }
            default -> throw new ServiceException("发送范围不合法");
        }
    }

    /**
     * 同步指定居民的接收记录：创建/编辑时落库，可见性由消息状态控制。
     */
    private void syncReceivers(Long messageId, String scopeType, List<Long> accountIds) {
        if (!SCOPE_USERS.equals(scopeType)) {
            receiverMapper.physicalDeleteByMessageId(messageId);
            return;
        }
        receiverMapper.physicalDeleteByMessageId(messageId);
        accountIds.stream().distinct().forEach(accountId -> insertReceiver(messageId, accountId, 0, null));
    }

    private void insertReceiver(Long messageId, Long accountId, int readFlag, LocalDateTime readAt) {
        MsgInfoReceiver receiver = new MsgInfoReceiver();
        receiver.setMessageId(messageId);
        receiver.setAccountId(accountId);
        receiver.setReadFlag(readFlag);
        receiver.setReadAt(readAt);
        receiverMapper.insert(receiver);
    }

    private MsgInfo requireEntity(Long id) {
        MsgInfo entity = mapper.selectById(id);
        if (entity == null) {
            throw ErrorCode.MSG_NOT_FOUND.exception();
        }
        return entity;
    }

    private int normalizeFlag(Integer flag) {
        return flag != null && flag == 1 ? 1 : 0;
    }

}
