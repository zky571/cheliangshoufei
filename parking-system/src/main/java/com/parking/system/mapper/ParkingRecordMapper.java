package com.parking.system.mapper;

import com.parking.system.entity.ParkingRecord;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 停车记录数据访问接口
 */
public interface ParkingRecordMapper {

    /**
     * 新增入场记录
     */
    @Insert("INSERT INTO t_parking_record (plate_number, entry_time) VALUES (#{plateNumber}, #{entryTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id") // 新增：返回自增ID
    int insertEntryRecord(ParkingRecord record);

    /**
     * 根据车牌查询未离场记录
     */
    @Select("SELECT * FROM t_parking_record WHERE plate_number = #{plateNumber} AND exit_time IS NULL")
    ParkingRecord selectByPlateNumber(String plateNumber);

    /**
     * 更新离场记录（费用）
     */
    @Update("UPDATE t_parking_record SET exit_time = #{exitTime}, total_fee = #{totalFee} WHERE id = #{id}")
    int updateExitRecord(ParkingRecord record);

    /**
     * 更新支付状态
     */
    @Update("UPDATE t_parking_record SET payment_status = #{status}, payment_method = #{method}, payment_time = #{time} WHERE plate_number = #{plateNumber} AND exit_time IS NOT NULL")
    // 新增：限制仅更新已离场记录，避免更新未离场记录的支付状态
    int updatePaymentStatus(@Param("plateNumber") String plateNumber,
                            @Param("status") Integer status,
                            @Param("method") String method,
                            @Param("time") LocalDateTime time);

    /**
     * 统计时间段入场数
     */
    @Select("SELECT COUNT(*) FROM t_parking_record WHERE entry_time BETWEEN #{start} AND #{end}")
    int countEntryByTime(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 统计时间段离场数
     */
    @Select("SELECT COUNT(*) FROM t_parking_record WHERE exit_time IS NOT NULL AND exit_time BETWEEN #{start} AND #{end}")
    // 修复：添加 exit_time IS NOT NULL 过滤未离场记录
    int countExitByTime(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 统计时间段营收（仅已支付）
     */
    @Select("SELECT IFNULL(SUM(total_fee), 0) FROM t_parking_record WHERE exit_time IS NOT NULL AND payment_status = 1 AND exit_time BETWEEN #{start} AND #{end}")
    // 修复1：IFNULL 避免返回 null；修复2：过滤已支付+已离场记录
    Double sumFeeByTime(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 按车型统计
     */
    @Select("SELECT c.car_type, COUNT(*) AS count FROM t_car c JOIN t_parking_record p ON c.plate_number = p.plate_number WHERE p.entry_time BETWEEN #{start} AND #{end} GROUP BY c.car_type")
    @Results({ // 新增：字段映射，解决返回结果为空的问题
            @Result(property = "carType", column = "car_type"),
            @Result(property = "count", column = "count")
    })
    List<CarTypeCount> countByCarType(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * 内部类：车型统计结果
     */
    interface CarTypeCount {
        String getCarType();
        Integer getCount();
    }
}