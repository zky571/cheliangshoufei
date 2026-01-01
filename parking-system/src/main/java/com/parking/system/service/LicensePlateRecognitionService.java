package com.parking.system.service;

import com.baidu.aip.ocr.AipOcr;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;

/**
 * 车牌识别服务（支持模拟模式/真实百度AI模式切换）
 */
@Service
public class LicensePlateRecognitionService {

    // ========== 核心配置 ==========
    // 模拟模式开关（true=调用百度AI，false=返回模拟车牌）
    @Value("${license.plate.ai.enable:false}")
    private boolean useRealAI;

    // 百度AI OCR配置（从配置文件读取，避免硬编码）
    @Value("${baidu.ocr.appid:}")
    private String appId;
    @Value("${baidu.ocr.apiKey:}")
    private String apiKey;
    @Value("${baidu.ocr.secretKey:}")
    private String secretKey;

    // 百度AI OCR客户端（单例）
    private AipOcr aipOcr;

    // ========== 初始化百度AI客户端 ==========
    // 懒加载初始化客户端，避免启动时校验密钥
    private AipOcr getAipOcrClient() {
        if (aipOcr == null && useRealAI) {
            // 校验密钥是否配置
            if (appId.isEmpty() || apiKey.isEmpty() || secretKey.isEmpty()) {
                throw new RuntimeException("百度AI OCR密钥未配置！请在application.yml中填写baidu.ocr相关配置");
            }
            aipOcr = new AipOcr(appId, apiKey, secretKey);
            // 可选：配置超时、重试等参数
            aipOcr.setConnectionTimeoutInMillis(5000);
            aipOcr.setSocketTimeoutInMillis(60000);
        }
        return aipOcr;
    }

    /**
     * 车牌识别核心方法
     * @param file 上传的车牌图片文件
     * @return 识别出的车牌号码（如：浙A77777）
     */
    public String recognizePlate(MultipartFile file) {
        // 1. 通用文件校验（前置拦截）
        validateFile(file);

        // 2. 模拟模式：直接返回固定车牌（开发/测试用）
        if (!useRealAI) {
            return "浙A77777";
        }

        // 3. 真实AI模式：调用百度云OCR识别
        return recognizeByBaiduAI(file);
    }

    /**
     * 通用文件校验
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传的图片文件为空");
        }
        // 校验文件类型（仅允许图片）
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("上传的文件不是图片类型，请上传jpg/png格式图片");
        }
        // 校验文件大小（限制5MB以内）
        long fileSize = file.getSize();
        if (fileSize > 5 * 1024 * 1024) {
            throw new RuntimeException("图片文件过大，最大支持5MB");
        }
    }

    /**
     * 调用百度AI OCR识别车牌
     */
    private String recognizeByBaiduAI(MultipartFile file) {
        try {
            // 获取百度AI客户端
            AipOcr client = getAipOcrClient();

            // 设置识别参数（只识别车牌）
            HashMap<String, String> options = new HashMap<>();
            options.put("detect_direction", "true"); // 检测图片方向
            options.put("accuracy", "high"); // 高精度识别

            // 读取图片字节数组
            byte[] imageBytes = file.getBytes();

            // 调用百度车牌识别接口
            JSONObject result = client.plateLicense(imageBytes, options);

            // 解析识别结果
            if (result.has("error_code")) {
                throw new RuntimeException("百度AI识别失败：" + result.getString("error_msg"));
            }
            JSONObject resultObj = result.getJSONArray("words_result").getJSONObject(0);
            String plateNumber = resultObj.getString("number");

            // 车牌号码格式化（去除空格/特殊字符）
            plateNumber = plateNumber.trim().replaceAll("\\s+", "");
            if (plateNumber.isEmpty()) {
                throw new RuntimeException("未识别到有效车牌号码");
            }

            return plateNumber;

        } catch (IOException e) {
            throw new RuntimeException("读取图片文件失败：" + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("百度AI车牌识别异常：" + e.getMessage());
        }
    }
}