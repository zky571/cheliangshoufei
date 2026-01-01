package com.parking.system.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 车辆实体类
 */
@Data
public class Car {
    private Long id;
    private String plateNumber; // 车牌号码
    private String carType; // 车型（小型/大型）
    private LocalDateTime createTime; // 创建时间
}