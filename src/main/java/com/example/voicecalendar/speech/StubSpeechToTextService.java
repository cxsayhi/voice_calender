package com.example.voicecalendar.speech;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StubSpeechToTextService implements SpeechToTextService {

    @Override
    public String transcribe(MultipartFile file) {
        throw new SpeechRecognitionNotConfiguredException(
                "语音识别服务尚未配置。请实现 SpeechToTextService，接入 Whisper、讯飞或阿里云 ASR 后再使用语音入口。"
        );
    }
}
