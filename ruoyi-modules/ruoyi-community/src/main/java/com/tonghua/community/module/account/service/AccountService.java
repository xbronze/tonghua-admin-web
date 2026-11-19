package com.tonghua.community.module.account.service;

import org.dromara.common.core.domain.PageResult;
import org.dromara.common.mybatis.core.page.PageQuery;
import com.tonghua.community.module.account.api.dto.AccountReq;
import com.tonghua.community.module.account.api.dto.AccountRoleVO;
import com.tonghua.community.module.account.api.dto.AccountSelfRegisterReq;
import com.tonghua.community.module.account.api.dto.AccountStatusReq;
import com.tonghua.community.module.account.api.dto.AccountVO;

import java.util.List;

/**
 * 居民账号服务。
 *
 * @author tonghua
 */
public interface AccountService {

    /**
     * 分页查询账号。
     *
     * @param communityId 社区，可为空
     * @param keyword     姓名/手机号关键字，可为空
     * @param status      状态，可为空
     * @param pageQuery   分页参数
     * @return 账号分页结果
     */
    PageResult<AccountVO> page(Long communityId, String keyword, String status, PageQuery pageQuery);

    /**
     * 查询账号详情。
     *
     * @param id 账号主键
     * @return 账号详情
     */
    AccountVO getDetail(Long id);

    /**
     * 后台新建居民账号（管理员录入）。
     *
     * <p>phone 为账号唯一标识，openid 必填（保持双轨登录能力）。</p>
     *
     * @param req 账号信息
     * @return 新建主键
     */
    Long create(AccountReq req);

    /**
     * 后台修改居民账号信息。
     *
     * <p>openid / unionid / registerAt / lastLoginAt 不可修改。</p>
     *
     * @param req 账号信息
     */
    void update(AccountReq req);

    /**
     * 自助注册（小程序端）。
     *
     * @param req 注册信息
     * @return 新建主键
     */
    Long selfRegister(AccountSelfRegisterReq req);

    /**
     * 管理员重置密码。
     *
     * @param accountId  账号主键
     * @param newPassword 新密码（明文，服务端 BCrypt 加密）
     */
    void resetPassword(Long accountId, String newPassword);

    /**
     * 修改账号状态。
     *
     * @param req 状态变更信息
     */
    void updateStatus(AccountStatusReq req);

    /**
     * 查询账号角色。
     *
     * @param accountId 账号主键
     * @return 角色列表
     */
    List<AccountRoleVO> listRoles(Long accountId);

}
