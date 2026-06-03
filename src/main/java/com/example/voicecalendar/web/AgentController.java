package com.example.voicecalendar.web;

import com.example.voicecalendar.agent.CalendarAgentService;
import com.example.voicecalendar.calendar.EventSourceType;
import com.example.voicecalendar.speech.SpeechToTextService;
import com.example.voicecalendar.web.dto.AgentInteractionResponse;
import com.example.voicecalendar.web.dto.TextInteractionRequest;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final CalendarAgentService calendarAgentService;
    private final SpeechToTextService speechToTextService;

    public AgentController(CalendarAgentService calendarAgentService, SpeechToTextService speechToTextService) {
        this.calendarAgentService = calendarAgentService;
        this.speechToTextService = speechToTextService;
    }

    @PostMapping("/text")
    public AgentInteractionResponse text(@Valid @RequestBody TextInteractionRequest request) {
        return calendarAgentService.handle(request.normalizedUserId(), request.content(), EventSourceType.TEXT);
    }

    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AgentInteractionResponse voice(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "userId", required = false) String userId
    ) {
        String content = speechToTextService.transcribe(file);
        String normalizedUserId = userId == null || userId.isBlank() ? "default" : userId;
        return calendarAgentService.handle(normalizedUserId, content, EventSourceType.VOICE);
    }
}
