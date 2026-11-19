package com.tonghua.community.module.account.service;

import com.tonghua.community.module.account.api.dto.RelatedPersonReq;
import com.tonghua.community.module.account.api.dto.RelatedPersonVO;

import java.util.List;

/**
 * 关联上课人服务。
 *
 * @author tonghua
 */
public interface RelatedPersonService {

    /**
     * 查询账号下的关联上课人。
     *
     * @param accountId 账号主键
     * @return 关联上课人列表
     */
    List<RelatedPersonVO> listByAccount(Long accountId);

    /**
     * 新增关联上课人。
     *
     * @param req 关联人信息
     * @return 新增主键
     */
    Long create(RelatedPersonReq req);

    /**
     * 修改关联上课人。
     *
     * @param req 关联人信息
     */
    void update(RelatedPersonReq req);

    /**
     * 删除关联上课人（逻辑删除，保留姓名原值）。
     *
     * @param id        关联人主键
     * @param accountId 当前账号
     */
    void delete(Long id, Long accountId);

}
