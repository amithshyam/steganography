package com.example.stegano_app.Service;

import com.example.stegano_app.Entity.Message;
import com.example.stegano_app.Repository.MsgRepository;
import com.example.stegano_app.Util.StegoDWT_DCT_Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Service
public class StegoDCTService {

    @Autowired
    private MsgRepository msgRepository;

    // Encode message from uploaded file, set path, save entity
    public String encodeMessageFromUpload(Message msg, MultipartFile file) throws Exception {
        // Save uploaded file temporarily
        File tempFile = File.createTempFile("upload_", ".png");
        file.transferTo(tempFile);

        // Encode using utility
        String outputPath = StegoDWT_DCT_Util.encode(
                tempFile.getAbsolutePath(),
                msg.getMsg(),
                msg.getKey(),
                msg.getId()  // ID might be null if not saved yet; can use a timestamp or UUID instead
        );

        // Set encoded image path in entity and save
        msg.setEncodedImgPath(outputPath);
        msgRepository.save(msg);

        tempFile.delete(); // clean up temp file
        return outputPath;
    }

    // Decode from file
    public String decodeFromFile(MultipartFile file, String key) throws Exception {
        File tempFile = File.createTempFile("encoded_", ".png");
        file.transferTo(tempFile);

        String message = StegoDWT_DCT_Util.decode(tempFile.getAbsolutePath(), key);

        tempFile.delete();
        return message;
    }
}
