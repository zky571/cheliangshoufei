package com.parking.system.service;

import com.parking.system.mapper.ParkingRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据统计服务类
 */
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final ParkingRecordMapper parkingRecordMapper;

    /**
     * 按时间段统计停车数据
     */
    public Map<String, Object> statisticsByTime(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> result = new HashMap<>();

        // 统计核心数据
        int totalEntry = parkingRecordMapper.countEntryByTime(startTime, endTime);
        int totalExit = parkingRecordMapper.countExitByTime(startTime, endTime);
        Double sumFee = parkingRecordMapper.sumFeeByTime(startTime, endTime);
        BigDecimal totalRevenue = sumFee == null ? BigDecimal.ZERO : BigDecimal.valueOf(sumFee).setScale(2);

        // 车型分布统计
        Map<String, Integer> carTypeCount = new HashMap<>();
        parkingRecordMapper.countByCarType(startTime, endTime).forEach(item -> {
            carTypeCount.put(item.getCarType(), item.getCount());
        });

        // 封装结果
        result.put("totalEntry", totalEntry);
        result.put("totalExit", totalExit);
        result.put("totalRevenue", totalRevenue);
        result.put("carTypeCount", carTypeCount);

        return result;
    }
}