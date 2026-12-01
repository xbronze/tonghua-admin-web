package com.tonghua.community.common.enums;

import cn.hutool.core.text.StrFormatter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;

/**
 * 桐花社区业务错误码。
 *
 * <p>码段与《详细设计说明书》3.2 节保持一致：通用 1xxxx、账号 2xxxx。</p>
 *
 * @author tonghua
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    SYSTEM_BUSY(10000, "系统繁忙，请稍后重试"),
    PARAM_INVALID(10001, "参数校验失败"),
    LOGIN_EXPIRED(10002, "登录已失效，请重新登录"),
    NO_PERMISSION(10003, "无操作权限"),
    REPEAT_SUBMIT(10004, "请求处理中，请勿重复提交"),
    DATA_NOT_FOUND(10006, "数据不存在"),
    STATE_NOT_ALLOWED(10007, "当前状态不允许该操作"),

    ACCOUNT_NOT_REGISTERED(20001, "账号未注册，请先选择社区完成注册"),
    COMMUNITY_NOT_SELECTED(20002, "未选择所属社区"),
    COMMUNITY_DISABLED(20003, "所属社区已停用，请联系运营"),
    CHANGE_APPLY_PENDING(20004, "社区变更申请审核中"),
    BOOKING_LIMITED(20005, "账号已被限制约课，解除时间 {}"),
    RELATED_PERSON_NOT_OWNED(20006, "关联上课人不属于当前账号"),
    NOT_TEACHER(20007, "当前账号不是老师"),
    SESSION_NOT_OWNED(20008, "该课次不属于本人授课"),
    ADMIN_PERMISSION_DENIED(20009, "后台权限不足"),
    KEEP_ONE_ADMIN(20010, "至少保留一个管理员"),

    COMMUNITY_NAME_EXISTS(20011, "社区名称已存在"),
    COMMUNITY_IN_USE(20012, "社区下仍存在有效账号，不可删除"),
    CHANGE_TARGET_INVALID(20013, "目标社区不可与当前社区相同"),
    RELATED_PERSON_LIMIT(20014, "关联上课人最多 10 个"),
    LIMIT_NOT_ACTIVE(20015, "当前账号不存在生效中的限制约课记录"),
    APPEAL_PENDING_EXISTS(20016, "已有审核中的申诉，请勿重复提交"),
    ACCOUNT_DISABLED(20017, "账号已停用"),
    TEACHER_ACCOUNT_BOUND(20018, "该账号已绑定其他老师档案"),
    COMMUNITY_CODE_EXISTS(20019, "社区编号已存在"),
    COMMUNITY_NOT_FOUND(20020, "所属社区不存在"),
    OPENID_EXISTS(20021, "该微信号已注册居民账号"),
    PHONE_EXISTS(20022, "该手机号已被其他账号使用"),
    LOGIN_FAILED(20023, "手机号或密码错误"),
    USER_NOT_REGISTERED(20024, "账号未注册，请先完成注册"),
    WX_LOGIN_NOT_CONFIGURED(20025, "微信登录未配置，请联系管理员"),
    WX_CODE_INVALID(20026, "微信登录凭证无效或已过期"),
    PASSWORD_INCORRECT(20027, "原密码不正确"),
    INVITE_CODE_INVALID(20028, "邀请码无效"),
    COMMUNITY_HAS_BIZ_DATA(20029, "社区下仍存在课程、场地等业务数据，不可删除"),
    PARAM_KEY_EXISTS(20030, "参数键已存在"),
    TEACHER_WECHAT_BIND_UNSUPPORTED(20031, "教师账号暂不支持绑定微信"),
    TEACHER_ONLY_FEATURE(20032, "该功能仅对居民账号开放"),

    COURSE_NOT_AVAILABLE(30001, "课程不存在或已下架"),
    SESSION_NOT_BOOKABLE(30002, "该课次不可预约"),
    SESSION_FULL(30003, "名额已满，请选择其他课次"),
    TEACHER_TIME_CONFLICT(30004, "与该老师已有课程时间冲突"),
    ROOM_TIME_CONFLICT(30005, "与该场地已有课程时间冲突"),
    CAPACITY_LESS_THAN_BOOKED(30006, "容量不能小于已占名额"),
    SESSION_HAS_BOOKING(30007, "该课次存在有效预约，不可删除"),
    CROSS_DAY_SESSION(30008, "不允许创建跨天课次"),
    TERM_FULL(30009, "班期名额已满"),
    TERM_NOT_ENROLLING(30010, "班期不在报名中"),
    CHILD_AGE_REQUIRED(30011, "少儿课必须设置适龄范围"),
    COURSE_CARD_NOT_CONFIGURED(30012, "该课程暂未配置可用卡，请联系运营"),
    TERM_HAS_SESSION(30013, "班期下已存在课次，请先清理课次后再删除"),
    TERM_HAS_BOOKING(30014, "班期已产生预约记录，不可删除"),
    TERM_HAS_ORDER(30015, "班期已产生报名订单，不可删除"),
    COURSE_HAS_TERM(30016, "课程下已存在班期，不可删除"),
    COURSE_HAS_SESSION(30017, "课程下已存在课次，不可删除"),
    COURSE_HAS_BOOKING(30018, "课程已产生预约记录，不可删除"),
    SESSION_HAS_RESCHEDULE(30019, "该课次存在调课申请记录，不可删除"),
    ROOM_IN_USE(30020, "场地已被班期或课次使用，不可删除"),
    TEACHER_IN_USE(30021, "老师已被课程或调课申请关联，不可删除"),

    BOOKING_NOT_FOUND(40001, "预约不存在"),
    SESSION_SEAT_TAKEN(40002, "名额已被占用，请重选"),
    ACTIVE_BOOKING_LIMIT(40003, "已达同时有效预约上限 {} 条"),
    BOOKING_DUPLICATE(40004, "该课次已有有效预约"),
    CANCEL_TOO_LATE(40005, "已超过可取消时间"),
    BOOKING_STATE_NOT_ALLOWED(40006, "预约状态不允许该操作"),
    ASSET_INSUFFICIENT(40007, "权益不足，请先购卡"),
    CHECKIN_TOO_EARLY(40008, "未到签到时间"),
    CHECKIN_CODE_INVALID(40009, "核销码无效或已过期"),
    ALREADY_CHECKED_IN(40010, "已于 {} 完成核销"),
    CHECKIN_NO_PERMISSION(40011, "无权核销该预约"),
    MAKEUP_TOO_LATE(40012, "已超过补核销申请时限"),
    MONTHLY_DAILY_LIMIT(40013, "通兑月卡当日预约次数已达上限"),

    ASSET_NOT_ENOUGH(50001, "权益不足"),
    ASSET_EXPIRED(50002, "权益已过期"),
    ASSET_STATE_NOT_ALLOWED(50003, "权益状态不允许该操作"),
    ORDER_NOT_FOUND(50004, "订单不存在"),
    ORDER_STATE_NOT_ALLOWED(50005, "订单状态不允许该操作"),
    ORDER_AMOUNT_INVALID(50006, "订单金额校验失败"),
    COUPON_INVALID(50007, "优惠券不可用"),
    COUPON_SINGLE_LIMIT(50008, "单笔订单仅可使用一张券"),
    COUPON_EXPIRED(50019, "优惠券已过期"),
    COUPON_LOCKED(50020, "优惠券已被其他订单占用"),
    COUPON_USED(50021, "优惠券已使用"),
    COUPON_SCOPE_MISMATCH(50022, "该优惠券不适用于此订单"),
    COUPON_THRESHOLD_NOT_MET(50023, "订单金额未达到优惠券使用门槛"),
    COUPON_STOCK_NOT_ENOUGH(50024, "优惠券库存不足，无法完成批量发放"),
    COUPON_TEMPLATE_INVALID(50025, "券模板配置不合法"),
    COUPON_CLAIM_NOT_ALLOWED(50026, "该优惠券暂不可领取"),
    COUPON_CLAIM_LIMIT(50027, "已达到该优惠券的领取上限"),
    COUPON_COMMUNITY_LIMIT(50028, "该优惠券仅限指定社区居民领取"),
    BALANCE_INSUFFICIENT(50009, "余额不足"),
    REFUND_NOT_ALLOWED(50010, "不符合退款规则"),
    REFUND_SINGLE_TOO_LATE(50011, "单次课开课前不足 {} 小时，不可申请退款"),
    REFUND_CARD_USED(50012, "次卡已使用或已过期，不可申请退款"),
    STOCK_INSUFFICIENT(50013, "库存不足"),
    WITHDRAW_NOT_ALLOWED(50014, "未达提现条件"),
    ASSET_TOTAL_LIMIT(50015, "超出权益总次数上限"),
    ASSET_NOT_OWNED(50016, "该权益卡不属于当前账号"),
    ASSET_NOT_APPLICABLE(50017, "该卡不适用于此课程"),
    ASSET_PRODUCT_INVALID(50018, "商品配置不合法：{}"),
    GROUPBUY_HAS_GROUP(50029, "拼团活动已产生拼团或订单，不可删除"),
    COUPON_TEMPLATE_HAS_ISSUE(50030, "券模板已发放优惠券，不可删除"),
    ASSET_PRODUCT_IN_USE(50031, "商品已被课程或订单关联，不可删除"),
    RECHARGE_PLAN_IN_USE(50032, "充值套餐已产生订单，不可删除"),

    MSG_TEMPLATE_DISABLED(60001, "消息模板未启用"),
    COLLECT_CLOSED(60003, "采集活动已截止"),
    COLLECT_REPEAT_SUBMIT(60004, "请勿重复提交"),
    MSG_NOT_FOUND(60005, "消息不存在"),
    COLLECT_HAS_SUBMIT(60006, "采集活动已收到提交记录，不可删除"),
    MSG_EVENT_CODE_EXISTS(60007, "模板事件码已存在");

    /**
     * 错误码
     */
    private final int code;

    /**
     * 面向用户的提示
     */
    private final String message;

    /**
     * 构造业务异常。
     *
     * @return 业务异常
     */
    public ServiceException exception() {
        return new ServiceException(message, code);
    }

    /**
     * 构造带占位符参数的业务异常。
     *
     * @param args 占位符参数
     * @return 业务异常
     */
    public ServiceException exception(Object... args) {
        return new ServiceException(StrFormatter.format(message, args), code);
    }

}
