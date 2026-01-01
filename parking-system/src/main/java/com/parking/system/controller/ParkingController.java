package com.parking.system.controller;

import com.parking.system.service.FeeCalculationService;
import com.parking.system.service.LicensePlateRecognitionService;
import com.parking.system.service.ParkingService;
import com.parking.system.service.StatisticsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 核心控制器（确保包路径：com.parking.system.controller）
 */
@RestController // 必须用@RestController，返回JSON
@RequestMapping("/api") // 全局接口前缀：/api
public class ParkingController {

    // 手动注入服务（不用Lombok，避免依赖问题）
    private final ParkingService parkingService;
    private final FeeCalculationService feeCalculationService;
    private final StatisticsService statisticsService;
    private final LicensePlateRecognitionService licensePlateRecognitionService;

    // 构造器注入（Spring自动装配）
    public ParkingController(
            ParkingService parkingService,
            FeeCalculationService feeCalculationService,
            StatisticsService statisticsService,
            LicensePlateRecognitionService licensePlateRecognitionService) {
        this.parkingService = parkingService;
        this.feeCalculationService = feeCalculationService;
        this.statisticsService = statisticsService;
        this.licensePlateRecognitionService = licensePlateRecognitionService;
    }

    // 1. 手动入场接口：POST /api/parking/entry/manual
    @PostMapping("/parking/entry/manual")
    public ResponseEntity<Map<String, Object>> manualEntry(
            @RequestParam("plateNumber") String plateNumber,
            @RequestParam("carType") String carType) {
        Map<String, Object> result = new HashMap<>();
        try {
            parkingService.carEntry(plateNumber, carType);
            result.put("code", 200);
            result.put("msg", "入场成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "入场失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // 2. 图片识别车牌接口（核心！）：POST /api/parking/entry/recognize
    @PostMapping("/parking/entry/recognize")
    public ResponseEntity<Map<String, Object>> recognizePlate(
            @RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 校验文件是否为空
            if (file == null || file.isEmpty()) {
                result.put("code", 400);
                result.put("msg", "请上传有效的图片文件");
                return ResponseEntity.badRequest().body(result);
            }

            // 调用百度AI识别车牌
            String plateNumber = licensePlateRecognitionService.recognizePlate(file);
            result.put("code", 200);
            result.put("data", plateNumber);
            result.put("msg", "车牌识别成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "识别失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // 3. 识别后自动入场：POST /api/parking/entry/auto
    @PostMapping("/parking/entry/auto")
    public ResponseEntity<Map<String, Object>> autoEntry(
            @RequestParam("plateNumber") String plateNumber,
            @RequestParam("carType") String carType) {
        Map<String, Object> result = new HashMap<>();
        try {
            parkingService.carEntry(plateNumber, carType);
            result.put("code", 200);
            result.put("msg", "自动入场成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "入场失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // 4. 计算停车费用：GET /api/parking/calculate
    @GetMapping("/parking/calculate")
    public ResponseEntity<Map<String, Object>> calculateFee(
            @RequestParam("plateNumber") String plateNumber) {
        Map<String, Object> result = new HashMap<>();
        try {
            BigDecimal fee = feeCalculationService.calculateFee(plateNumber);
            result.put("code", 200);
            result.put("data", fee);
            result.put("msg", "费用计算成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "计算失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // 5. 确认支付：POST /api/payment/confirm
    @PostMapping("/payment/confirm")
    public ResponseEntity<Map<String, Object>> confirmPayment(
            @RequestParam("plateNumber") String plateNumber) {
        Map<String, Object> result = new HashMap<>();
        try {
            parkingService.confirmPayment(plateNumber);
            result.put("code", 200);
            result.put("msg", "支付成功，离场完成");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "支付失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // 6. 生成支付二维码：GET /api/payment/generate
    @GetMapping("/payment/generate")
    public ResponseEntity<Map<String, Object>> generateQrCode(
            @RequestParam("plateNumber") String plateNumber) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 新增：入参校验，避免空车牌
            if (plateNumber == null || plateNumber.trim().isEmpty()) {
                result.put("code", 400);
                result.put("msg", "车牌号码不能为空");
                return ResponseEntity.badRequest().body(result);
            }
            // 替换为合规的免费二维码占位图（无版权、无违规内容）
            String qrCodeUrl = "https://img.icons8.com/fluency/96/000000/qr-code.png";

            // 增强返回数据：关联车牌+有效期，贴合业务场景
            Map<String, Object> qrData = new HashMap<>();
            qrData.put("qrCodeUrl", qrCodeUrl);
            qrData.put("plateNumber", plateNumber);
            qrData.put("expireTime", "5分钟"); // 模拟二维码有效期

            result.put("code", 200);
            result.put("data", qrData); // 返回组合数据，而非仅图片地址
            result.put("msg", "二维码生成成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "生成失败：" + e.getMessage());
            // 异常兜底：返回错误占位图，避免前端裂图
            result.put("data", "https://img.icons8.com/ios/100/000000/error--v1.png");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }

    // 7. 数据统计：POST /api/statistics/query
    @PostMapping("/statistics/query")
    public ResponseEntity<Map<String, Object>> queryStatistics(
            @RequestParam("startTime") String startTime,
            @RequestParam("endTime") String endTime) {
        Map<String, Object> result = new HashMap<>();
        try {
            LocalDateTime start = LocalDateTime.parse(startTime);
            LocalDateTime end = LocalDateTime.parse(endTime);
            Map<String, Object> stats = statisticsService.statisticsByTime(start, end);
            result.put("code", 200);
            result.put("data", stats);
            result.put("msg", "统计成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "统计失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }
}