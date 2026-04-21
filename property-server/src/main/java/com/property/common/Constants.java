package com.property.common;

public class Constants {
    /** 用户状态 */
    public static final int USER_STATUS_DISABLED = 0;
    public static final int USER_STATUS_ENABLED = 1;

    /** 角色编码 */
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_STAFF = "STAFF";
    public static final String ROLE_OWNER = "OWNER";

    /** 房屋状态 */
    public static final int HOUSE_VACANT = 0;
    public static final int HOUSE_OCCUPIED = 1;
    public static final int HOUSE_RENTED = 2;

    /** 公告状态 */
    public static final int NOTICE_DRAFT = 0;
    public static final int NOTICE_PUBLISHED = 1;

    /** 报修状态 */
    public static final int REPAIR_PENDING = 0;
    public static final int REPAIR_PROCESSING = 1;
    public static final int REPAIR_COMPLETED = 2;
    public static final int REPAIR_CANCELLED = 3;

    /** 投诉状态 */
    public static final int COMPLAINT_PENDING = 0;
    public static final int COMPLAINT_PROCESSING = 1;
    public static final int COMPLAINT_PROCESSED = 2;
    public static final int COMPLAINT_CLOSED = 3;

    /** 车位状态 */
    public static final int PARKING_FREE = 0;
    public static final int PARKING_RENTED = 1;
    public static final int PARKING_SOLD = 2;

    /** 访客状态 */
    public static final int VISITOR_RESERVED = 0;
    public static final int VISITOR_ARRIVED = 1;
    public static final int VISITOR_LEFT = 2;
    public static final int VISITOR_CANCELLED = 3;

    /** 费用账单状态 */
    public static final int FEE_UNPAID = 0;
    public static final int FEE_PAID = 1;
    public static final int FEE_PARTIAL = 2;
}
