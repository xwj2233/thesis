package com.property.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 费用账单导出VO
 */
@Data
public class FeeBillExportVO {

    @ExcelProperty("账单编号")
    @ColumnWidth(20)
    private String billNo;

    @ExcelProperty("房屋ID")
    @ColumnWidth(10)
    private Long houseId;

    @ExcelProperty("费用类型")
    @ColumnWidth(12)
    private String feeTypeName;

    @ExcelProperty("账单月份")
    @ColumnWidth(12)
    private String billMonth;

    @ExcelProperty("用量")
    @ColumnWidth(10)
    private String usageAmount;

    @ExcelProperty("应缴金额")
    @ColumnWidth(12)
    private String amount;

    @ExcelProperty("实缴金额")
    @ColumnWidth(12)
    private String paidAmount;

    @ExcelProperty("缴费状态")
    @ColumnWidth(10)
    private String statusText;

    @ExcelProperty("缴费方式")
    @ColumnWidth(10)
    private String payMethod;

    @ExcelProperty("缴费时间")
    @ColumnWidth(20)
    private String payTime;

    @ExcelProperty("创建时间")
    @ColumnWidth(20)
    private String createTime;
}
