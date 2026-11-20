package com.tonghua.community.module.account.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.account.api.dto.AccountReq;
import com.tonghua.community.module.account.api.dto.AccountRoleVO;
import com.tonghua.community.module.account.api.dto.AccountSelfRegisterReq;
import com.tonghua.community.module.account.api.dto.AccountStatusReq;
import com.tonghua.community.module.account.api.dto.AccountVO;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.AccountRole;
import com.tonghua.community.module.account.entity.Community;
import com.tonghua.community.module.account.enums.EnableStatus;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.AccountRoleMapper;
import com.tonghua.community.module.account.mapper.CommunityMapper;
import com.tonghua.community.module.account.service.AccountService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 居民账号服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountMapper accountMapper;
    private final AccountRoleMapper accountRoleMapper;
    private final CommunityMapper communityMapper;

    @Override
    public PageResult<AccountVO> page(Long communityId, String keyword, String status, PageQuery pageQuery) {
        LambdaQueryWrapper<Account> lqw = Wrappers.lambdaQuery();
        lqw.eq(communityId != null, Account::getCommunityId, communityId);
        lqw.eq(StringUtils.isNotBlank(status), Account::getStatus, status);
        lqw.and(StringUtils.isNotBlank(keyword), w -> w
            .like(Account::getRealName, keyword)
            .or().like(Account::getPhone, keyword));
        lqw.orderByDesc(Account::getRegisterAt);
        Page<AccountVO> page = accountMapper.selectVoPage(pageQuery.build(), lqw);
        List<AccountVO> records = page.getRecords();
        fillCommunityName(records);
        records.forEach(vo -> vo.setPhone(maskPhone(vo.getPhone())));
        return PageResult.build(records, page.getTotal());
    }

    @Override
    public AccountVO getDetail(Long id) {
        AccountVO vo = accountMapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillCommunityName(List.of(vo));
        vo.setPhone(maskPhone(vo.getPhone()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(AccountReq req) {
        checkCommunityExists(req.getCommunityId());
        checkPhoneUnique(req.getPhone(), null);

        Account entity = MapstructUtils.convert(req, Account.class);
        entity.setId(null);
        // 后台新建：openid 用占位值（管理员无法获知用户微信 openid）
        entity.setOpenid(buildManualOpenid());
        entity.setUnionid(null);
        entity.setPassword(BCrypt.hashpw(req.getPassword(), BCrypt.gensalt()));
        entity.setRegisterAt(LocalDateTime.now());
        entity.setLastLoginAt(null);
        entity.setPrivacyConfirmedAt(LocalDateTime.now());
        entity.setStatus(parseStatus(req.getStatus(), EnableStatus.ENABLED).name());
        accountMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AccountReq req) {
        Account existing = accountMapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        // 社区变更校验
        if (!Objects.equals(existing.getCommunityId(), req.getCommunityId())) {
            checkCommunityExists(req.getCommunityId());
        }
        // 手机号唯一性校验（排除自身）
        if (StringUtils.isNotBlank(req.getPhone())
            && !Objects.equals(existing.getPhone(), req.getPhone())) {
            checkPhoneUnique(req.getPhone(), req.getId());
        }

        Account entity = MapstructUtils.convert(req, Account.class);
        // 不可修改字段
        entity.setOpenid(null);
        entity.setUnionid(null);
        entity.setRegisterAt(null);
        entity.setLastLoginAt(null);
        entity.setPrivacyConfirmedAt(null);
        // 密码空值保护：为空则不修改
        if (StringUtils.isBlank(entity.getPassword())) {
            entity.setPassword(null);
        } else {
            entity.setPassword(BCrypt.hashpw(req.getPassword(), BCrypt.gensalt()));
        }
        entity.setStatus(parseStatus(req.getStatus(), existing.getStatus() != null
            ? EnableStatus.valueOf(existing.getStatus()) : EnableStatus.ENABLED).name());
        accountMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long selfRegister(AccountSelfRegisterReq req) {
        checkOpenidUnique(req.getOpenid(), null);
        checkCommunityExists(req.getCommunityId());
        checkPhoneUnique(req.getPhone(), null);
        if (!Boolean.TRUE.equals(req.getPrivacyConfirmed())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }

        Account entity = new Account();
        // 手机号注册无微信身份时写入占位 openid，保持唯一索引可用
        entity.setOpenid(StringUtils.isNotBlank(req.getOpenid()) ? req.getOpenid() : buildManualOpenid());
        entity.setUnionid(req.getUnionid());
        entity.setRealName(req.getRealName());
        entity.setPhone(req.getPhone());
        entity.setPassword(BCrypt.hashpw(req.getPassword(), BCrypt.gensalt()));
        entity.setCommunityId(req.getCommunityId());
        entity.setStatus(EnableStatus.ENABLED.name());
        entity.setRegisterAt(LocalDateTime.now());
        entity.setPrivacyConfirmedAt(LocalDateTime.now());
        accountMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long accountId, String newPassword) {
        Account existing = accountMapper.selectById(accountId);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        Account update = new Account();
        update.setId(accountId);
        update.setPassword(BCrypt.hashpw(newPassword, BCrypt.gensalt()));
        accountMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(AccountStatusReq req) {
        Account existing = accountMapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        Account entity = new Account();
        entity.setId(req.getId());
        entity.setStatus(parseStatus(req.getStatus()).name());
        entity.setRemark(req.getRemark());
        accountMapper.updateById(entity);
    }

    @Override
    public List<AccountRoleVO> listRoles(Long accountId) {
        return accountRoleMapper.selectVoList(Wrappers.<AccountRole>lambdaQuery()
            .eq(AccountRole::getAccountId, accountId)
            .orderByDesc(AccountRole::getGrantedAt));
    }

    // ----------------------- 私有工具方法 -----------------------

    /**
     * 生成手工录入账号的占位 openid（保持全局唯一，避免唯一索引冲突）。
     */
    private String buildManualOpenid() {
        return "MANUAL-" + UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 校验所属社区存在。
     */
    private void checkCommunityExists(Long communityId) {
        if (communityMapper.selectById(communityId) == null) {
            throw ErrorCode.COMMUNITY_NOT_FOUND.exception();
        }
    }

    /**
     * 校验 openid 唯一。
     */
    private void checkOpenidUnique(String openid, Long excludeId) {
        if (StringUtils.isBlank(openid)) {
            return;
        }
        Long count = accountMapper.selectCount(Wrappers.<Account>lambdaQuery()
            .eq(Account::getOpenid, openid)
            .ne(excludeId != null, Account::getId, excludeId));
        if (count != null && count > 0) {
            throw ErrorCode.OPENID_EXISTS.exception();
        }
    }

    /**
     * 校验手机号全局唯一。
     */
    private void checkPhoneUnique(String phone, Long excludeId) {
        if (StringUtils.isBlank(phone)) {
            return;
        }
        Long count = accountMapper.selectCount(Wrappers.<Account>lambdaQuery()
            .eq(Account::getPhone, phone)
            .ne(excludeId != null, Account::getId, excludeId));
        if (count != null && count > 0) {
            throw ErrorCode.PHONE_EXISTS.exception();
        }
    }

    /**
     * 批量填充社区名称。
     */
    private void fillCommunityName(List<AccountVO> records) {
        if (records.isEmpty()) {
            return;
        }
        Set<Long> communityIds = records.stream()
            .map(AccountVO::getCommunityId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (communityIds.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = communityMapper.selectByIds(communityIds).stream()
            .collect(Collectors.toMap(Community::getId, Community::getName, (a, b) -> a));
        records.forEach(vo -> vo.setCommunityName(nameMap.get(vo.getCommunityId())));
    }

    /**
     * 手机号脱敏。
     */
    private String maskPhone(String phone) {
        if (StringUtils.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    /**
     * 解析账号状态（带默认值）。
     */
    private EnableStatus parseStatus(String status, EnableStatus def) {
        if (StringUtils.isBlank(status)) {
            return def;
        }
        try {
            return EnableStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
    }

    /**
     * 解析账号状态。
     */
    private EnableStatus parseStatus(String status) {
        return parseStatus(status, null);
    }

}
