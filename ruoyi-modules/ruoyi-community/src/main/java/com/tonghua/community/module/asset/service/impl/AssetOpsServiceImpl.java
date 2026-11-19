package com.tonghua.community.module.asset.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.asset.entity.AstAccount;
import com.tonghua.community.module.asset.entity.AstBalance;
import com.tonghua.community.module.asset.entity.AstBalanceFlow;
import com.tonghua.community.module.asset.entity.AstFlow;
import com.tonghua.community.module.asset.entity.AstFreeze;
import com.tonghua.community.module.asset.mapper.AstAccountMapper;
import com.tonghua.community.module.asset.mapper.AstBalanceFlowMapper;
import com.tonghua.community.module.asset.mapper.AstBalanceMapper;
import com.tonghua.community.module.asset.mapper.AstFlowMapper;
import com.tonghua.community.module.asset.mapper.AstFreezeMapper;
import com.tonghua.community.module.asset.service.AssetOpsService;

import java.time.LocalDateTime;

/**
 * 权益与余额操作服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AssetOpsServiceImpl implements AssetOpsService {

    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String FREEZE_FROZEN = "FROZEN";
    private static final String FREEZE_SETTLED = "SETTLED";
    private static final String FREEZE_RELEASED = "RELEASED";

    private final AstAccountMapper assetMapper;
    private final AstFreezeMapper freezeMapper;
    private final AstFlowMapper flowMapper;
    private final AstBalanceMapper balanceMapper;
    private final AstBalanceFlowMapper balanceFlowMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long freeze(Long assetId, String bizType, Long bizId) {
        AstFreeze existing = freezeMapper.selectOne(Wrappers.<AstFreeze>lambdaQuery()
            .eq(AstFreeze::getBizType, bizType)
            .eq(AstFreeze::getBizId, bizId)
            .last("limit 1"));
        if (existing != null) {
            return existing.getId();
        }
        AstAccount asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw ErrorCode.ASSET_NOT_ENOUGH.exception();
        }
        if (!STATUS_ACTIVE.equals(asset.getStatus())) {
            throw ErrorCode.ASSET_STATE_NOT_ALLOWED.exception();
        }
        if (asset.getValidTo() != null && asset.getValidTo().isBefore(LocalDateTime.now())) {
            throw ErrorCode.ASSET_EXPIRED.exception();
        }
        int before = asset.getRemainQty() == null ? 0 : asset.getRemainQty();
        int rows = assetMapper.update(null, Wrappers.<AstAccount>lambdaUpdate()
            .setSql("remain_qty = remain_qty - 1, frozen_qty = frozen_qty + 1")
            .eq(AstAccount::getId, assetId)
            .gt(AstAccount::getRemainQty, 0));
        if (rows == 0) {
            throw ErrorCode.ASSET_NOT_ENOUGH.exception();
        }
        AstFreeze freeze = new AstFreeze();
        freeze.setAssetId(assetId);
        freeze.setBizType(bizType);
        freeze.setBizId(bizId);
        freeze.setQty(1);
        freeze.setStatus(FREEZE_FROZEN);
        freezeMapper.insert(freeze);
        recordFlow(asset, "FREEZE", -1, before, before - 1, bizType, bizId, null, null, "asset:" + bizType + ":" + bizId + ":FREEZE");
        return freeze.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settle(Long freezeId) {
        AstFreeze freeze = freezeMapper.selectById(freezeId);
        if (freeze == null || !FREEZE_FROZEN.equals(freeze.getStatus())) {
            return;
        }
        AstAccount asset = assetMapper.selectById(freeze.getAssetId());
        if (asset == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        int remain = asset.getRemainQty() == null ? 0 : asset.getRemainQty();
        assetMapper.update(null, Wrappers.<AstAccount>lambdaUpdate()
            .setSql("frozen_qty = GREATEST(frozen_qty - 1, 0), used_qty = used_qty + 1")
            .eq(AstAccount::getId, asset.getId()));
        freezeMapper.update(null, Wrappers.<AstFreeze>lambdaUpdate()
            .set(AstFreeze::getStatus, FREEZE_SETTLED)
            .set(AstFreeze::getSettledAt, LocalDateTime.now())
            .eq(AstFreeze::getId, freezeId));
        recordFlow(asset, "SETTLE", 0, remain, remain, freeze.getBizType(), freeze.getBizId(), null, null,
            "asset:" + freeze.getBizType() + ":" + freeze.getBizId() + ":SETTLE");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void release(Long freezeId) {
        AstFreeze freeze = freezeMapper.selectById(freezeId);
        if (freeze == null || !FREEZE_FROZEN.equals(freeze.getStatus())) {
            return;
        }
        AstAccount asset = assetMapper.selectById(freeze.getAssetId());
        if (asset == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        int remain = asset.getRemainQty() == null ? 0 : asset.getRemainQty();
        assetMapper.update(null, Wrappers.<AstAccount>lambdaUpdate()
            .setSql("frozen_qty = GREATEST(frozen_qty - 1, 0), remain_qty = remain_qty + 1")
            .eq(AstAccount::getId, asset.getId()));
        freezeMapper.update(null, Wrappers.<AstFreeze>lambdaUpdate()
            .set(AstFreeze::getStatus, FREEZE_RELEASED)
            .set(AstFreeze::getReleasedAt, LocalDateTime.now())
            .eq(AstFreeze::getId, freezeId));
        recordFlow(asset, "RELEASE", 1, remain, remain + 1, freeze.getBizType(), freeze.getBizId(), null, null,
            "asset:" + freeze.getBizType() + ":" + freeze.getBizId() + ":RELEASE");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long grant(Long accountId, String assetType, Long productId, String productName,
                      int totalQty, int validDays, Integer dailyLimit, String sourceOrderNo) {
        AstAccount asset = new AstAccount();
        asset.setAccountId(accountId);
        asset.setAssetType(assetType);
        asset.setProductId(productId);
        asset.setProductName(productName);
        asset.setTotalQty(totalQty);
        asset.setRemainQty(totalQty);
        asset.setFrozenQty(0);
        asset.setUsedQty(0);
        asset.setValidFrom(LocalDateTime.now());
        asset.setValidTo(validDays > 0 ? LocalDateTime.now().plusDays(validDays) : null);
        asset.setDailyLimit(dailyLimit);
        asset.setSourceOrderNo(sourceOrderNo);
        asset.setStatus(STATUS_ACTIVE);
        asset.setVersion(0);
        assetMapper.insert(asset);
        recordFlow(asset, "MANUAL_ADD", totalQty, 0, totalQty, "ORDER", null, null, "购买发放",
            "asset:GRANT:" + asset.getId());
        return asset.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void manualChange(Long assetId, int qty, Long operatorId, String reason) {
        AstAccount asset = assetMapper.selectById(assetId);
        if (asset == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        int before = asset.getRemainQty() == null ? 0 : asset.getRemainQty();
        int after = before + qty;
        if (after < 0) {
            throw ErrorCode.ASSET_NOT_ENOUGH.exception();
        }
        if (qty > 0) {
            assetMapper.update(null, Wrappers.<AstAccount>lambdaUpdate()
                .setSql("remain_qty = remain_qty + " + qty + ", total_qty = total_qty + " + qty)
                .eq(AstAccount::getId, assetId));
        } else if (qty < 0) {
            int rows = assetMapper.update(null, Wrappers.<AstAccount>lambdaUpdate()
                .setSql("remain_qty = remain_qty - " + (-qty))
                .eq(AstAccount::getId, assetId)
                .ge(AstAccount::getRemainQty, -qty));
            if (rows == 0) {
                throw ErrorCode.ASSET_NOT_ENOUGH.exception();
            }
        }
        recordFlow(asset, qty >= 0 ? "MANUAL_ADD" : "MANUAL_DEDUCT", qty, before, after,
            "MANUAL", null, operatorId, reason, "asset:MANUAL:" + assetId + ":" + System.nanoTime());
    }

    @Override
    public long balanceOf(Long accountId) {
        AstBalance balance = getBalance(accountId, false);
        return balance == null || balance.getBalance() == null ? 0L : balance.getBalance();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeBalance(Long accountId, long amount, String flowType, String bizType, Long bizId,
                              String remark, String idemKey) {
        Long exists = balanceFlowMapper.selectCount(Wrappers.<AstBalanceFlow>lambdaQuery()
            .eq(AstBalanceFlow::getIdemKey, idemKey));
        if (exists != null && exists > 0) {
            return;
        }
        AstBalance balance = getBalance(accountId, true);
        long before = balance.getBalance() == null ? 0L : balance.getBalance();
        long after = before + amount;
        if (after < 0) {
            throw ErrorCode.BALANCE_INSUFFICIENT.exception();
        }
        AstBalanceFlow flow = new AstBalanceFlow();
        flow.setAccountId(accountId);
        flow.setFlowType(flowType);
        flow.setChangeAmount(amount);
        flow.setBeforeAmount(before);
        flow.setAfterAmount(after);
        flow.setBizType(bizType);
        flow.setBizId(bizId);
        flow.setRemark(remark);
        flow.setIdemKey(idemKey);
        balanceFlowMapper.insert(flow);
        long recharge = balance.getTotalRecharge() == null ? 0L : balance.getTotalRecharge();
        long consume = balance.getTotalConsume() == null ? 0L : balance.getTotalConsume();
        if ("RECHARGE".equals(flowType) && amount > 0) {
            recharge += amount;
        }
        if (amount < 0) {
            consume += -amount;
        }
        balanceMapper.update(null, Wrappers.<AstBalance>lambdaUpdate()
            .set(AstBalance::getBalance, after)
            .set(AstBalance::getTotalRecharge, recharge)
            .set(AstBalance::getTotalConsume, consume)
            .eq(AstBalance::getId, balance.getId()));
    }

    /**
     * 查询或创建账户余额。
     *
     * @param accountId 账号
     * @param create    不存在时是否创建
     * @return 余额记录，可为空
     */
    private AstBalance getBalance(Long accountId, boolean create) {
        AstBalance balance = balanceMapper.selectOne(Wrappers.<AstBalance>lambdaQuery()
            .eq(AstBalance::getAccountId, accountId)
            .last("limit 1"));
        if (balance != null || !create) {
            return balance;
        }
        AstBalance created = new AstBalance();
        created.setAccountId(accountId);
        created.setBalance(0L);
        created.setTotalRecharge(0L);
        created.setTotalConsume(0L);
        created.setVersion(0);
        balanceMapper.insert(created);
        return created;
    }

    /**
     * 写入权益流水。
     *
     * @param asset     权益账户
     * @param flowType  流水类型
     * @param changeQty 变动次数
     * @param before    变动前
     * @param after     变动后
     * @param bizType   业务类型
     * @param bizId     业务主键
     * @param operatorId 操作人
     * @param reason    原因
     * @param idemKey   幂等键
     */
    private void recordFlow(AstAccount asset, String flowType, int changeQty, int before, int after,
                            String bizType, Long bizId, Long operatorId, String reason, String idemKey) {
        AstFlow flow = new AstFlow();
        flow.setAssetId(asset.getId());
        flow.setAccountId(asset.getAccountId());
        flow.setFlowType(flowType);
        flow.setChangeQty(changeQty);
        flow.setBeforeQty(before);
        flow.setAfterQty(after);
        flow.setBizType(bizType);
        flow.setBizId(bizId);
        flow.setOperatorId(operatorId);
        flow.setReason(reason);
        flow.setIdemKey(idemKey);
        flowMapper.insert(flow);
    }

}
