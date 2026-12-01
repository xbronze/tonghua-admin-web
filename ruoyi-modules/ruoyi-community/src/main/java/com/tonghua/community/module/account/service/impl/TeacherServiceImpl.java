package com.tonghua.community.module.account.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.crypto.digest.BCrypt;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.account.api.dto.TeacherAccountOptionVO;
import com.tonghua.community.module.account.api.dto.TeacherReq;
import com.tonghua.community.module.account.api.dto.TeacherVO;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.AccountRole;
import com.tonghua.community.module.account.entity.Community;
import com.tonghua.community.module.account.entity.Teacher;
import com.tonghua.community.module.account.enums.EnableStatus;
import com.tonghua.community.module.account.enums.RoleCode;
import com.tonghua.community.module.account.enums.RoleStatus;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.AccountRoleMapper;
import com.tonghua.community.module.account.mapper.CommunityMapper;
import com.tonghua.community.module.account.mapper.TeacherMapper;
import com.tonghua.community.module.account.service.TeacherService;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.RescheduleApply;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.RescheduleApplyMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 老师档案服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final TeacherMapper teacherMapper;
    private final AccountMapper accountMapper;
    private final AccountRoleMapper accountRoleMapper;
    private final CommunityMapper communityMapper;
    private final CourseMapper courseMapper;
    private final RescheduleApplyMapper rescheduleApplyMapper;

    @Override
    public PageResult<TeacherVO> page(Long communityId, String keyword, String status, PageQuery pageQuery) {
        LambdaQueryWrapper<Teacher> lqw = Wrappers.lambdaQuery();
        lqw.eq(communityId != null, Teacher::getCommunityId, communityId);
        lqw.eq(StringUtils.isNotBlank(status), Teacher::getStatus, status);
        lqw.and(StringUtils.isNotBlank(keyword), w -> w
            .like(Teacher::getName, keyword)
            .or().like(Teacher::getPhone, keyword));
        lqw.orderByDesc(Teacher::getCreatedAt);
        Page<TeacherVO> page = teacherMapper.selectVoPage(pageQuery.build(), lqw);
        List<TeacherVO> records = page.getRecords();
        fillNames(records);
        return PageResult.build(records, page.getTotal());
    }

    @Override
    public List<TeacherAccountOptionVO> listAccountOptions(Long id, String keyword) {
        List<Account> accounts;
        if (id != null) {
            Account account = accountMapper.selectById(id);
            accounts = account == null ? List.of() : List.of(account);
        } else {
            accounts = accountMapper.selectList(Wrappers.<Account>lambdaQuery()
                .eq(Account::getStatus, EnableStatus.ENABLED.name())
                .and(StringUtils.isNotBlank(keyword), w -> w
                    .like(Account::getRealName, keyword)
                    .or().like(Account::getPhone, keyword))
                .orderByDesc(Account::getId)
                .last("LIMIT 20"));
        }
        return accounts.stream().map(account -> {
            TeacherAccountOptionVO vo = new TeacherAccountOptionVO();
            vo.setId(account.getId());
            vo.setRealName(account.getRealName());
            vo.setPhone(account.getPhone());
            vo.setCommunityId(account.getCommunityId());
            return vo;
        }).toList();
    }

    @Override
    public TeacherVO getDetail(Long id) {
        TeacherVO vo = teacherMapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillNames(List.of(vo));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(TeacherReq req) {
        checkCommunity(req.getCommunityId());
        Account account = checkAccountBinding(req.getAccountId(), null);
        Teacher entity = MapstructUtils.convert(req, Teacher.class);
        entity.setId(null);
        entity.setStatus(StringUtils.isBlank(req.getStatus())
            ? EnableStatus.ENABLED.name() : parseStatus(req.getStatus()).name());
        if (account != null) {
            // 绑定居民账号：姓名/手机号/所属社区以账号实名主数据为准，密码以居民账号为准
            entity.setPassword(null);
            entity.setName(account.getRealName());
            entity.setPhone(account.getPhone());
            entity.setCommunityId(account.getCommunityId());
        } else {
            // 未绑定的独立教师账号：手机号用于登录需唯一，密码独立设置
            checkPhoneAvailable(req.getPhone(), null);
            entity.setPassword(encodePassword(req.getPassword()));
        }
        teacherMapper.insert(entity);
        syncTeacherRole(entity.getId(), req.getAccountId());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TeacherReq req) {
        Teacher existing = teacherMapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        checkCommunity(req.getCommunityId());
        Account account = checkAccountBinding(req.getAccountId(), req.getId());
        Teacher entity = MapstructUtils.convert(req, Teacher.class);
        entity.setId(req.getId());
        if (StringUtils.isNotBlank(req.getStatus())) {
            entity.setStatus(parseStatus(req.getStatus()).name());
        } else {
            entity.setStatus(null);
        }
        if (account != null) {
            // 绑定居民账号：密码以居民账号为准，不单独维护
            entity.setPassword(null);
            entity.setName(account.getRealName());
            entity.setPhone(account.getPhone());
            entity.setCommunityId(account.getCommunityId());
        } else {
            checkPhoneAvailable(req.getPhone(), req.getId());
            // 密码为空表示不修改（updateById 跳过 null 字段）
            entity.setPassword(encodePassword(req.getPassword()));
        }
        teacherMapper.updateById(entity);
        syncTeacherRole(req.getId(), req.getAccountId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        Teacher existing = teacherMapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        teacherMapper.update(null, Wrappers.<Teacher>lambdaUpdate()
            .set(Teacher::getStatus, parseStatus(status).name())
            .eq(Teacher::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Teacher existing = teacherMapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        assertTeacherUnused(id);
        teacherMapper.deleteById(id);
        syncTeacherRole(id, null);
    }

    /**
     * 校验老师无下游引用：课程、调课申请任一关联均禁止删除。
     *
     * @param id 老师主键
     */
    private void assertTeacherUnused(Long id) {
        Long courseCount = courseMapper.selectCount(Wrappers.<Course>lambdaQuery()
            .eq(Course::getTeacherId, id));
        if (courseCount != null && courseCount > 0) {
            throw ErrorCode.TEACHER_IN_USE.exception();
        }
        Long rescheduleCount = rescheduleApplyMapper.selectCount(Wrappers.<RescheduleApply>lambdaQuery()
            .eq(RescheduleApply::getTeacherId, id));
        if (rescheduleCount != null && rescheduleCount > 0) {
            throw ErrorCode.TEACHER_IN_USE.exception();
        }
    }

    /**
     * 校验老师手机号在老师档案内唯一（逻辑删除数据由查询自动过滤）。
     *
     * @param phone     手机号，为空跳过
     * @param excludeId 排除的老师主键
     */
    private void checkPhoneAvailable(String phone, Long excludeId) {
        if (StringUtils.isBlank(phone)) {
            return;
        }
        Long count = teacherMapper.selectCount(Wrappers.<Teacher>lambdaQuery()
            .eq(Teacher::getPhone, phone.trim())
            .ne(excludeId != null, Teacher::getId, excludeId));
        if (count != null && count > 0) {
            throw ErrorCode.PHONE_EXISTS.exception();
        }
    }

    /**
     * 密码加密：入参为空返回 null 表示不修改密码。
     *
     * @param password 明文密码
     * @return BCrypt 密文，未提供返回 null
     */
    private String encodePassword(String password) {
        return StringUtils.isBlank(password)
            ? null : BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /**
     * 校验社区存在（社区可为空）。
     *
     * @param communityId 社区主键
     */
    private void checkCommunity(Long communityId) {
        if (communityId == null) {
            return;
        }
        if (communityMapper.selectById(communityId) == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
    }

    /**
     * 校验账号绑定唯一，并返回账号信息。
     *
     * @param accountId 账号主键，可为空
     * @param excludeId 排除的老师主键
     * @return 账号信息，未绑定时返回 null
     */
    private Account checkAccountBinding(Long accountId, Long excludeId) {
        if (accountId == null) {
            return null;
        }
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw ErrorCode.ACCOUNT_NOT_REGISTERED.exception();
        }
        if (!EnableStatus.ENABLED.name().equals(account.getStatus())) {
            throw ErrorCode.ACCOUNT_DISABLED.exception();
        }
        Long count = teacherMapper.selectCount(Wrappers.<Teacher>lambdaQuery()
            .eq(Teacher::getAccountId, accountId)
            .ne(excludeId != null, Teacher::getId, excludeId));
        if (count != null && count > 0) {
            throw ErrorCode.TEACHER_ACCOUNT_BOUND.exception();
        }
        return account;
    }

    /**
     * 同步账号的教师角色：绑定时授予/激活，解绑时停用。
     *
     * @param teacherId 老师主键
     * @param accountId 账号主键，为空表示解绑
     */
    private void syncTeacherRole(Long teacherId, Long accountId) {
        accountRoleMapper.update(null, Wrappers.<AccountRole>lambdaUpdate()
            .set(AccountRole::getStatus, RoleStatus.DISABLED.name())
            .eq(AccountRole::getRoleCode, RoleCode.TEACHER.name())
            .eq(AccountRole::getBizRefId, teacherId));
        if (accountId == null) {
            return;
        }
        AccountRole role = accountRoleMapper.selectOne(Wrappers.<AccountRole>lambdaQuery()
            .eq(AccountRole::getAccountId, accountId)
            .eq(AccountRole::getRoleCode, RoleCode.TEACHER.name())
            .last("LIMIT 1"));
        if (role == null) {
            role = new AccountRole();
            role.setAccountId(accountId);
            role.setRoleCode(RoleCode.TEACHER.name());
            role.setBizRefId(teacherId);
            role.setStatus(RoleStatus.ACTIVE.name());
            role.setGrantedAt(LocalDateTime.now());
            accountRoleMapper.insert(role);
        } else {
            accountRoleMapper.update(null, Wrappers.<AccountRole>lambdaUpdate()
                .set(AccountRole::getBizRefId, teacherId)
                .set(AccountRole::getStatus, RoleStatus.ACTIVE.name())
                .eq(AccountRole::getId, role.getId()));
        }
    }

    /**
     * 批量填充社区名称与账号昵称。
     *
     * @param records 老师列表
     */
    private void fillNames(List<TeacherVO> records) {
        if (records.isEmpty()) {
            return;
        }
        Set<Long> communityIds = records.stream()
            .map(TeacherVO::getCommunityId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, String> communityNameMap = communityIds.isEmpty() ? Map.of()
            : communityMapper.selectByIds(communityIds).stream()
            .collect(Collectors.toMap(Community::getId, Community::getName, (a, b) -> a));

        Set<Long> accountIds = records.stream()
            .flatMap(vo -> Stream.of(vo.getAccountId()))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, String> accountNameMap = accountIds.isEmpty() ? Map.of()
            : accountMapper.selectByIds(accountIds).stream()
            .collect(Collectors.toMap(Account::getId, Account::getRealName, (a, b) -> a));

        records.forEach(vo -> {
            if (communityNameMap != null && communityNameMap.size() > 0) {
                vo.setCommunityName(communityNameMap.get(vo.getCommunityId()));
            }
            if (accountNameMap != null && accountNameMap.size() > 0) {
                vo.setAccountNickname(accountNameMap.get(vo.getAccountId()));
            }
        });
    }

    /**
     * 解析老师状态。
     *
     * @param status 状态码值
     * @return 状态枚举
     */
    private EnableStatus parseStatus(String status) {
        try {
            return EnableStatus.valueOf(status);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
    }

}
