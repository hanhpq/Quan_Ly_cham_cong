package com.ptit.chamcong.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Cấu hình <b>Spring Security</b>: xác thực bằng form đăng nhập và phân quyền theo URL.
 * <ul>
 *   <li>{@code /login}, {@code /css/**}, {@code /js/**}, {@code /error}: ai cũng truy cập được.</li>
 *   <li>{@code /admin/**}: chỉ ROLE_QUAN_TRI.</li>
 *   <li>{@code /manager/**}: chỉ ROLE_QUAN_LY.</li>
 *   <li>Các URL khác: phải đăng nhập.</li>
 * </ul>
 * CSRF được bật mặc định; các form Thymeleaf tự chèn token CSRF.
 */
@Configuration
@EnableWebSecurity
public class CauHinhBaoMat {

    /**
     * Bộ mã hoá mật khẩu BCrypt (băm có muối), dùng khi tạo / đổi mật khẩu và khi đăng nhập.
     *
     * @return PasswordEncoder BCrypt
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Chuỗi bộ lọc bảo mật: quy tắc phân quyền, trang đăng nhập, đăng xuất.
     *
     * @param http đối tượng cấu hình HttpSecurity
     * @return SecurityFilterChain đã cấu hình
     * @throws Exception lỗi cấu hình của Spring Security
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/error").permitAll()
                .requestMatchers("/admin/**").hasRole("QUAN_TRI")
                .requestMatchers("/manager/**").hasRole("QUAN_LY")
                .anyRequest().authenticated())
            .formLogin(bieuMau -> bieuMau
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }
}
