package com.parking.system.service;

import com.parking.system.entity.Car;
import com.parking.system.entity.ParkingRecord;
import com.parking.system.mapper.CarMapper;
import com.parking.system.mapper.ParkingRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 费用计算服务类
 */
@Service
@RequiredArgsConstructor
public class FeeCalculationService {

    private final ParkingRecordMapper parkingRecordMapper;
    private final CarMapper carMapper;

    // 费率配置：小型车100元/小时，大型车200元/小时
    private static final double SMALL_CAR_RATE = 100.0;
    private static final double LARGE_CAR_RATE = 200.0;

    /**
     * 计算停车费用
     */
    public BigDecimal calculateFee(String plateNumber) {
        // 查询未离场记录
        ParkingRecord record = parkingRecordMapper.selectByPlateNumber(plateNumber);
        if (record == null) {
            throw new RuntimeException("未查询到该车牌的入场记录");
        }

        LocalDateTime entryTime = record.getEntryTime();
        LocalDateTime exitTime = LocalDateTime.now(); // 默认当前时间离场

        // 计算停车时长（不足1小时按1小时算）
        Duration duration = Duration.between(entryTime, exitTime);
        long hours = duration.toHours();
        if (duration.toMinutes() % 60 != 0) {
            hours += 1;
        }
        if (hours <= 0) {
            return BigDecimal.ZERO;
        }

        // 获取车型
        Car car = carMapper.selectByPlateNumber(plateNumber);
        double rate = "大型".equals(car.getCarType()) ? LARGE_CAR_RATE : SMALL_CAR_RATE;

        // 计算费用（保留2位小数）
        BigDecimal totalFee = BigDecimal.valueOf(hours * rate).setScale(2, RoundingMode.HALF_UP);

        // 更新离场记录
        record.setExitTime(exitTime);
        record.setTotalFee(totalFee);
        parkingRecordMapper.updateExitRecord(record);

        return totalFee;
    }
}