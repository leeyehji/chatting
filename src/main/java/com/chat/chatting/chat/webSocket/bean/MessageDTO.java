package com.chat.chatting.chat.webSocket.bean;

import lombok.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MessageDTO {
    //메세지 타입: 입장, 채팅, 퇴장
    public enum  MessageType{
        JOIN, TALK, LEAVE
    }

    private  MessageType messageType;
    private Long chatRoomId;
    private String message;
}
