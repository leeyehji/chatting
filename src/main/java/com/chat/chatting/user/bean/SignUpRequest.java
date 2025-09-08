package com.chat.chatting.user.bean;

import lombok.Data;

@Data
public class SignUpRequest {
    private String username;
    private String password;

    private String nickname;
}
