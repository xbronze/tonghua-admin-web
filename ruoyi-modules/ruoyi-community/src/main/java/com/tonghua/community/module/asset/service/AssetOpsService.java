package com.tonghua.community.module.asset.service;

/**
 * 权益与余额操作服务。
 *
 * <p>供预约、核销、交易等域复用，统一维护权益账户、冻结单、流水与余额。</p>
 *
 * @author tonghua
 */
public interface AssetOpsService {

    /**
     * 冻结一次权益。
     *
     * @param assetId 权益账户
     * @param bizType 业务类型
     * @param bizId   业务主键
     * @return 冻结单主键
     */
    Long freeze(Long assetId, String bizType, Long bizId);

    /**
     * 结算冻结（核销完成）。
     *
     * @param freezeId 冻结单主键
     */
    void settle(Long freezeId);

    /**
     * 释放冻结（取消预约）。
     *
     * @param freezeId 冻结单主键
     */
    void release(Long freezeId);

    /**
     * 发放权益账户。
     *
     * @param accountId     账号
     * @param assetType     类型
     * @param productId     商品
     * @param productName   名称快照
     * @param totalQty      总次数
     * @param validDays     有效天数
     * @param dailyLimit    月卡每日上限
     * @param sourceOrderNo 来源订单号
     * @return 权益账户主键
     */
    Long grant(Long accountId, String assetType, Long productId, String productName,
               int totalQty, int validDays, Integer dailyLimit, String sourceOrderNo);

    /**
     * 手工增减权益次数。
     *
     * @param assetId    权益账户
     * @param qty        变动次数（正增负减）
     * @param operatorId 操作人
     * @param reason     原因
     */
    void manualChange(Long assetId, int qty, Long operatorId, String reason);

    /**
     * 查询账户余额。
     *
     * @param accountId 账号
     * @return 余额（分）
     */
    long balanceOf(Long accountId);

    /**
     * 变更账户余额。
     *
     * @param accountId 账号
     * @param amount    变动金额（正增负减，分）
     * @param flowType  流水类型
     * @param bizType   业务类型
     * @param bizId     业务主键
     * @param remark    备注
     * @param idemKey   幂等键
     */
    void changeBalance(Long accountId, long amount, String flowType, String bizType, Long bizId,
                       String remark, String idemKey);

}
