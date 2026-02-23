package com.example.msoutlook.service;

import com.example.msoutlook.dto.MailMessageDto;
import com.microsoft.graph.models.Message;
import com.microsoft.graph.serviceclient.GraphServiceClient;
import com.microsoft.graph.users.item.messages.MessagesRequestBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MailService {

    private final GraphServiceClient graphClient;

    @Value("${app.mailbox.user-id}")
    private String mailboxUserId;

    public MailService(GraphServiceClient graphClient) {
        this.graphClient = graphClient;
    }

    /**
     * List the most recent messages in the mailbox.
     *
     * @param top   number of messages to retrieve (max 999)
     * @param skip  number of messages to skip (for pagination)
     * @return list of message DTOs
     */
    public List<MailMessageDto> listMessages(int top, int skip) {
        var response = graphClient
                .users()
                .byUserId(mailboxUserId)
                .messages()
                .get(req -> {
                    req.queryParameters.top = top;
                    req.queryParameters.skip = skip;
                    req.queryParameters.orderby = new String[]{"receivedDateTime DESC"};
                    req.queryParameters.select = new String[]{
                            "id", "subject", "from", "receivedDateTime", "bodyPreview", "isRead"
                    };
                });

        if (response == null || response.getValue() == null) {
            return Collections.emptyList();
        }

        return response.getValue().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve a single message by its ID.
     *
     * @param messageId the Graph message ID
     * @return the message DTO
     */
    public Optional<MailMessageDto> getMessage(String messageId) {
        Message message = graphClient
                .users()
                .byUserId(mailboxUserId)
                .messages()
                .byMessageId(messageId)
                .get(req -> req.queryParameters.select = new String[]{
                        "id", "subject", "from", "receivedDateTime", "bodyPreview", "isRead", "body"
                });

        return Optional.ofNullable(message).map(this::toDto);
    }

    // -------------------------------------------------------------------------

    private MailMessageDto toDto(Message msg) {
        String from = Optional.ofNullable(msg.getFrom())
                .map(f -> f.getEmailAddress())
                .map(e -> e.getAddress())
                .orElse(null);

        String receivedAt = Optional.ofNullable(msg.getReceivedDateTime())
                .map(Objects::toString)
                .orElse(null);

        return new MailMessageDto(
                msg.getId(),
                msg.getSubject(),
                from,
                receivedAt,
                msg.getBodyPreview(),
                Boolean.TRUE.equals(msg.getIsRead())
        );
    }
}
