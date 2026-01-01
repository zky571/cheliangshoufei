package com.parking.system.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付记录实体类
 */
@Data
public class Payment {
    private Long id;
    private Long recordId; // 关联停车记录ID
    private String outTradeNo; // 外部交易号
    private BigDecimal totalAmount; // 支付金额
    private Integer paymentStatus; // 支付状态
    private String paymentMethod; // 支付方式
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime callbackTime; // 回调时间
}