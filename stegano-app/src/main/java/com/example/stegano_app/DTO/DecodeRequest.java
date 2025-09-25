package com.example.stegano_app.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DecodeRequest {
    private Long messageId;
    private String key;
}
