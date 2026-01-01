package com.parking.system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 停车记录实体类
 */
@Data
public class ParkingRecord {
    private Long id;
    private String plateNumber; // 车牌号码
    private LocalDateTime entryTime; // 入场时间
    private LocalDateTime exitTime; // 离场时间
    private BigDecimal totalFee; // 总费用
    private Integer paymentStatus; // 支付状态（0未付/1已付）
    private String paymentMethod; // 支付方式
    private LocalDateTime paymentTime; // 支付时间
}