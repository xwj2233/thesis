package com.property.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DashboardVO {
    private Long userCount;
    private Long buildingCount;
    private Long houseCount;
    private Long occupiedHouseCount;
    private String occupancyRate;
    private Long parkingCount;
    private Long pendingRepairCount;
    private Long pendingComplaintCount;
    private Long todayVisitorCount;
    private BigDecimal monthlyFeeAmount;
    private Integer totalHouses;
    private Integer occupiedHouses;
    private Integer totalParkings;
    private Integer usedParkings;
    private Integer pendingRepairs;
    private Integer pendingComplaints;
    private Integer unpaidBills;
    private BigDecimal unpaidAmount;
    private BigDecimal monthlyFeeCollected;
}
