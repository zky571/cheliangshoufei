package com.parking.system.service;

import com.parking.system.entity.Car;
import com.parking.system.entity.ParkingRecord;
import com.parking.system.mapper.CarMapper;
import com.parking.system.mapper.ParkingRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

/**
 * 核心停车业务服务类
 * 修复点：1. 重复入场校验 2. 支付状态更新范围限制 3. 事务+异常处理 4. 日志记录
 */
@Slf4j  // 新增：日志记录，方便排查问题
@Service
@RequiredArgsConstructor
public class ParkingService {

    private final CarMapper carMapper;
    private final ParkingRecordMapper parkingRecordMapper;

    /**
     * 车辆入场（手动输入车牌）
     * 修复：添加重复入场校验 + 事务控制 + 异常处理
     */
    @Transactional(rollbackFor = Exception.class)  // 新增：事务，确保车辆和记录插入原子性
    public String carEntry(String plateNumber, String carType) {
        // 1. 入参校验（避免空值/非法车牌）
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("车牌号码不能为空");
        }
        if (carType == null || carType.trim().isEmpty()) {
            carType = "小型";  // 默认车型
        }

        // 2. 核心校验：检查该车牌是否已有未离场记录（解决重复入场）
        ParkingRecord existRecord = parkingRecordMapper.selectByPlateNumber(plateNumber);
        if (existRecord != null) {
            String errorMsg = "车牌【" + plateNumber + "】已有未离场记录，无法重复入场";
            log.warn(errorMsg);  // 记录警告日志
            throw new RuntimeException(errorMsg);  // 抛出异常，触发事务回滚
        }

        // 3. 检查车辆是否已存在，不存在则新增
        Car car = carMapper.selectByPlateNumber(plateNumber);
        if (car == null) {
            car = new Car();
            car.setPlateNumber(plateNumber);
            car.setCarType(carType);
            carMapper.insertCar(car);
            log.info("车牌【{}】不存在，已新增车辆信息，车型：{}", plateNumber, carType);
        } else {
            log.info("车牌【{}】已存在，车型：{}", plateNumber, car.getCarType());
        }

        // 4. 新增入场记录（确保仅插入1条）
        ParkingRecord record = new ParkingRecord();
        record.setPlateNumber(plateNumber);
        record.setEntryTime(LocalDateTime.now());
        int insertResult = parkingRecordMapper.insertEntryRecord(record);
        if (insertResult <= 0) {
            throw new RuntimeException("车牌【" + plateNumber + "】入场记录插入失败");
        }

        String successMsg = "车牌【" + plateNumber + "】入场成功，入场时间：" + record.getEntryTime();
        log.info(successMsg);
        return successMsg;
    }

    /**
     * 确认支付
     * 修复：限制仅更新「已离场未支付」的记录 + 校验记录存在性
     */
    @Transactional(rollbackFor = Exception.class)
    public String confirmPayment(String plateNumber) {
        // 1. 入参校验
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("车牌号码不能为空");
        }

        // 2. 校验：查询该车牌是否有「已离场未支付」的记录
        // 先查未离场记录（不能支付）
        ParkingRecord unExitRecord = parkingRecordMapper.selectByPlateNumber(plateNumber);
        if (unExitRecord != null) {
            String errorMsg = "车牌【" + plateNumber + "】尚未离场，无法支付";
            log.warn(errorMsg);
            throw new RuntimeException(errorMsg);
        }

        // 3. 更新支付状态（仅更新已离场、未支付的记录）
        int updateResult = parkingRecordMapper.updatePaymentStatus(
                plateNumber,
                1,  // 支付状态：1=已付
                "支付宝",
                LocalDateTime.now()
        );

        if (updateResult <= 0) {
            String errorMsg = "车牌【" + plateNumber + "】支付状态更新失败（无待支付记录）";
            log.warn(errorMsg);
            throw new RuntimeException(errorMsg);
        }

        String successMsg = "车牌【" + plateNumber + "】支付成功，支付方式：支付宝，支付时间：" + LocalDateTime.now();
        log.info(successMsg);
        return successMsg;
    }
}