package com.example.msoutlook.controller;

import com.example.msoutlook.dto.MailMessageDto;
import com.example.msoutlook.service.MailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mail")
public class MailController {

    private final MailService mailService;

    public MailController(MailService mailService) {
        this.mailService = mailService;
    }

    /**
     * GET /api/mail/messages?top=25&skip=0
     * List messages in the configured mailbox.
     */
    @GetMapping("/messages")
    public ResponseEntity<List<MailMessageDto>> listMessages(
            @RequestParam(defaultValue = "25") int top,
            @RequestParam(defaultValue = "0")  int skip) {

        List<MailMessageDto> messages = mailService.listMessages(top, skip);
        return ResponseEntity.ok(messages);
    }

    /**
     * GET /api/mail/messages/{messageId}
     * Retrieve a specific message by its Graph ID.
     */
    @GetMapping("/messages/{messageId}")
    public ResponseEntity<MailMessageDto> getMessage(@PathVariable String messageId) {
        return mailService.getMessage(messageId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
