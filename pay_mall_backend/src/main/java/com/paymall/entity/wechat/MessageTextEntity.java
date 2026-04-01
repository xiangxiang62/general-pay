package com.paymall.entity.wechat;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;

/**
 * 微信消息-文本消息
 *
 */
@XStreamAlias("xml")
@Data
public class MessageTextEntity {
    @XStreamAlias("ToUserName")
    private String toUserName;
    @XStreamAlias("FromUserName")
    private String fromUserName;
    @XStreamAlias("CreateTime")
    private Long createTime;
    @XStreamAlias("MsgType")
    private String msgType;
    @XStreamAlias("Event")
    private String event;
    @XStreamAlias("EventKey")
    private String eventKey;
    @XStreamAlias("MsgId")
    private String msgId;
    @XStreamAlias("Ticket")
    private String ticket;
    @XStreamAlias("Content")
    private String content;
}
