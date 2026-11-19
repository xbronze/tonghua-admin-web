package com.tonghua.community.module.account.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.MapstructUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.account.api.dto.RelatedPersonReq;
import com.tonghua.community.module.account.api.dto.RelatedPersonVO;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.RelatedPerson;
import com.tonghua.community.module.account.enums.RelatedType;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.RelatedPersonMapper;
import com.tonghua.community.module.account.service.RelatedPersonService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 关联上课人服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class RelatedPersonServiceImpl implements RelatedPersonService {

    /**
     * 单账号关联上课人上限
     */
    private static final int MAX_RELATED_PERSON = 10;

    private final RelatedPersonMapper relatedPersonMapper;
    private final AccountMapper accountMapper;

    @Override
    public List<RelatedPersonVO> listByAccount(Long accountId) {
        return relatedPersonMapper.selectVoList(Wrappers.<RelatedPerson>lambdaQuery()
            .eq(RelatedPerson::getAccountId, accountId)
            .orderByAsc(RelatedPerson::getType)
            .orderByAsc(RelatedPerson::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RelatedPersonReq req) {
        Account account = accountMapper.selectById(req.getAccountId());
        if (account == null) {
            throw ErrorCode.ACCOUNT_NOT_REGISTERED.exception();
        }
        Long count = relatedPersonMapper.selectCount(Wrappers.<RelatedPerson>lambdaQuery()
            .eq(RelatedPerson::getAccountId, req.getAccountId()));
        if (count != null && count >= MAX_RELATED_PERSON) {
            throw ErrorCode.RELATED_PERSON_LIMIT.exception();
        }
        RelatedPerson entity = MapstructUtils.convert(req, RelatedPerson.class);
        entity.setId(null);
        entity.setAccountId(req.getAccountId());
        entity.setType(parseType(req.getType()).name());
        entity.setDeletedAt(null);
        relatedPersonMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RelatedPersonReq req) {
        RelatedPerson existing = relatedPersonMapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!existing.getAccountId().equals(req.getAccountId())) {
            throw ErrorCode.RELATED_PERSON_NOT_OWNED.exception();
        }
        RelatedPerson entity = MapstructUtils.convert(req, RelatedPerson.class);
        entity.setId(existing.getId());
        entity.setAccountId(existing.getAccountId());
        entity.setType(parseType(req.getType()).name());
        relatedPersonMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long accountId) {
        RelatedPerson existing = relatedPersonMapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!existing.getAccountId().equals(accountId)) {
            throw ErrorCode.RELATED_PERSON_NOT_OWNED.exception();
        }
        RelatedPerson update = new RelatedPerson();
        update.setId(id);
        update.setDeletedAt(LocalDateTime.now());
        relatedPersonMapper.updateById(update);
        relatedPersonMapper.deleteById(id);
    }

    /**
     * 解析关联人类型。
     *
     * @param type 类型码值
     * @return 类型枚举
     */
    private RelatedType parseType(String type) {
        try {
            return RelatedType.valueOf(type);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
    }

}
