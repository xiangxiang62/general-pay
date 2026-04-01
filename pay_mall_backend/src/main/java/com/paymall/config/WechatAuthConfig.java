package com.paymall.config;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 注入微信公众号配置类
 *
 * @author 墨涵
 */
@ConfigurationProperties(prefix = "weixin.config")
@Component
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WechatAuthConfig {
    private String appId;
    private String appSecret;
    private String originId;
    private String token;
}
