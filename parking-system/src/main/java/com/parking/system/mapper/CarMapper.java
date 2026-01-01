package com.parking.system.mapper;

import com.parking.system.entity.Car;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;

/**
 * 车辆数据访问接口
 */
public interface CarMapper {

    /**
     * 根据车牌查询车辆
     */
    @Select("SELECT * FROM t_car WHERE plate_number = #{plateNumber}")
    Car selectByPlateNumber(String plateNumber);

    /**
     * 添加车辆
     */
    @Insert("INSERT INTO t_car (plate_number, car_type) VALUES (#{plateNumber}, #{carType})")
    int insertCar(Car car);
}