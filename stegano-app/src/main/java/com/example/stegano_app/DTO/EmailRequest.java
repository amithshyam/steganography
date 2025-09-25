package com.example.stegano_app.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailRequest {
    private String receiverMail;   // comes from Message.receiverMail
    private String msg;            // comes from Message.msg
    private String encodedImgPath; // comes from Message.encodedImgPath
    private String key;            // optional, for security
}