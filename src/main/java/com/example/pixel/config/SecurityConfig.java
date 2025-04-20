package com.example.pixel.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                // 允许匿名访问登录注册
                .antMatchers("/login", "/register").anonymous()
                // 管理员接口需要认证
                .antMatchers("/admin/**","/account").authenticated()
                // 静态资源放行
                .antMatchers("/css/**", "/js/**", "/images/**").permitAll()
                // 其他请求全部放行
                .anyRequest().permitAll()
            .and()
            .formLogin()
                // 自定义登录页
                .loginPage("/login")
                // 登录成功跳转
                .defaultSuccessUrl("/")
                .permitAll()
            .and()
            .logout()
                // 自定义注销页
                .logoutUrl("/logout")
                // 注销成功跳转
                .logoutSuccessUrl("/")
                //销毁会话
                .invalidateHttpSession(true)
                //删除指定的cookie
                .deleteCookies("JSESSIONID")
                .permitAll()
            .and()
            // 禁用CSRF方便测试
            .csrf().disable();
    }
}
