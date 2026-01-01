package com.parking.system.mapper;
import java.time.LocalDateTime;
import com.parking.system.entity.Payment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;
/**
 * 支付记录数据访问接口
 */
public interface PaymentMapper {

    /**
     * 新增支付记录
     */
    @Insert("INSERT INTO t_payment (record_id, out_trade_no, total_amount, payment_status, payment_method) VALUES (#{recordId}, #{outTradeNo}, #{totalAmount}, #{paymentStatus}, #{paymentMethod})")
    int insertPayment(Payment payment);

    /**
     * 根据交易号查询支付记录
     */
    @Select("SELECT * FROM t_payment WHERE out_trade_no = #{outTradeNo}")
    Payment selectByOutTradeNo(String outTradeNo);

    /**
     * 更新支付状态
     */
    @Update("UPDATE t_payment SET payment_status = #{status}, callback_time = #{time} WHERE out_trade_no = #{outTradeNo}")
    int updatePaymentStatus(@Param("outTradeNo") String outTradeNo, @Param("status") Integer status, @Param("time") LocalDateTime time);
}