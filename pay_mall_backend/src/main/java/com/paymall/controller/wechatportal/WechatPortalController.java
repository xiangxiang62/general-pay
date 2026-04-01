package com.paymall.controller.wechatportal;

import cn.hutool.core.util.StrUtil;
import com.paymall.config.WechatAuthConfig;
import com.paymall.entity.wechat.MessageTextEntity;
import com.paymall.utils.wechat.SignatureUtil;
import com.paymall.utils.wechat.XmlUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 微信服务对接
 */

@Slf4j
@RestController
@RequestMapping("/api/v1/wechat/portal/")
public class WechatPortalController {
    private static final String ENCRYPT_TYPE_AES = "aes";

    @Resource
    private WechatAuthConfig wechatAuthConfig;

    private final Map<String, String> openidsMap = new ConcurrentHashMap<>();

    @GetMapping(value = "receive", produces = "text/plain;charset=utf-8")
    public String get(@RequestParam(name = "signature") String signature,
                      @RequestParam(name = "timestamp") String timestamp,
                      @RequestParam(name = "nonce") String nonce,
                      @RequestParam(name = "echostr") String echostr) {
//        如果不清楚第一次可以@RequestParam Map<String, String> params 来解释
//        log.info("wechat auth params: {}", params);
//        微信的传入参{signature=f5c11ecaeb3f8496450c84dbef0763e8b9c9760c,echostr=1369950266921582069, timestamp=1775052212,nonce=2010563880}
        log.info("进入微信服务验证");
        if (StrUtil.hasEmpty(signature) || StrUtil.hasEmpty(timestamp) || StrUtil.hasEmpty(nonce) || StrUtil.hasEmpty(echostr)) {
            throw new IllegalArgumentException("请求参数非法，请核实！");
        }

        boolean check = SignatureUtil.checkSignature(wechatAuthConfig.getToken(), signature, timestamp, nonce);
        if (!check) {
            log.error("微信服务验证失败");
            return null;
        }
        log.info("微信服务验证成功");
        return echostr;

    }

    @PostMapping(value = "/receive", produces = "application/xml;charset=UTF-8")
    public String post(@RequestBody String requestBody,
                       @RequestParam("signature") String signature,
                       @RequestParam("timestamp") String timestamp,
                       @RequestParam("nonce") String nonce,
                       @RequestParam(name = "openid", required = false) String openid,
                       @RequestParam(name = "encrypt_type", required = false) String encType,
                       @RequestParam(name = "msg_signature", required = false) String msgSignature) {
        log.info("进入微信服务处理");
        if (ENCRYPT_TYPE_AES.equalsIgnoreCase(encType)) {
            log.warn("当前仅实现明文模式回复，收到加密消息，msgSignature: {}", msgSignature);
            return "success";
        }

        boolean check = SignatureUtil.checkSignature(wechatAuthConfig.getToken(), signature, timestamp, nonce);
        if (!check) {
            log.error("微信消息签名校验失败");
            return "success";
        }

        MessageTextEntity messageTextEntity = XmlUtil.xmlToBean(requestBody, MessageTextEntity.class);
        if (messageTextEntity == null || StrUtil.isBlank(messageTextEntity.getFromUserName())) {
            log.error("微信消息解析失败: {}", requestBody);
            return "success";
        }

        String actualOpenId = StrUtil.blankToDefault(openid, messageTextEntity.getFromUserName());
        log.info("微信服务处理用户{}参数: {}", actualOpenId, requestBody);

        if ("event".equalsIgnoreCase(messageTextEntity.getMsgType())) {
            return handleEventMessage(messageTextEntity, actualOpenId);
        }

        if ("text".equalsIgnoreCase(messageTextEntity.getMsgType())) {
            String content = StrUtil.blankToDefault(messageTextEntity.getContent(), "");
            return buildMessageTextEntity(messageTextEntity, "你好，这是您刚发的消息：" + content);
        }

        log.info("暂不处理的消息类型: {}", messageTextEntity.getMsgType());
        return "success";

    }

    private String handleEventMessage(MessageTextEntity messageTextEntity, String openid) {
        String event = StrUtil.blankToDefault(messageTextEntity.getEvent(), "").toLowerCase();
        if ("subscribe".equals(event) || "scan".equals(event)) {
            boolean firstSeen = openidsMap.putIfAbsent(openid, openid) == null;
            if (firstSeen) {
                log.info("用户{}首次进入，事件: {}", openid, event);
                return buildMessageTextEntity(messageTextEntity, "登录成功，感谢使用");
            }
            return buildMessageTextEntity(messageTextEntity, "欢迎回来");
        }

        log.info("暂不处理的事件类型: {}", event);
        return "success";
    }

    private String buildMessageTextEntity(MessageTextEntity requestMessage, String content) {
        MessageTextEntity res = new MessageTextEntity();
        // 回复消息时，需要交换消息的发送方和接收方
        res.setFromUserName(requestMessage.getToUserName());
        res.setToUserName(requestMessage.getFromUserName());
        res.setCreateTime(System.currentTimeMillis() / 1000L);
        res.setMsgType("text");
        res.setContent(content);
        return XmlUtil.beanToXml(res);
    }


}
