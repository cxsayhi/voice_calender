package com.example.voicecalendar.speech;

import org.springframework.web.multipart.MultipartFile;

public interface SpeechToTextService {

    String transcribe(MultipartFile file);
}
