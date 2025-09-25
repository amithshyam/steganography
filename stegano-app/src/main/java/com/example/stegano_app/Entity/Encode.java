package com.example.stegano_app.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "encode")
public class Encode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "encodedpath")
    private String encodedImgPath;   // path to encoded image

    @ManyToOne
    @JoinColumn(name = "message_id")
    private Message message;        // foreign key to Message entity// optional: store key used for encoding
}
