package com.ptit.chamcong;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi động ứng dụng Spring Boot "Hệ thống website quản lý chấm công".
 * <p>{@code @SpringBootApplication} bật tự động cấu hình, quét thành phần (component scan)
 * trong package {@code com.ptit.chamcong} và các package con (controller, service, repository...).
 */
@SpringBootApplication
public class ChamCongApplication {
    /**
     * Điểm vào của chương trình: khởi chạy máy chủ nhúng Tomcat (cổng 8080 theo application.properties).
     *
     * @param args tham số dòng lệnh (không sử dụng)
     */
    public static void main(String[] args) {
        SpringApplication.run(ChamCongApplication.class, args);
    }
}
