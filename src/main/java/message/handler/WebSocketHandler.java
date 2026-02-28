package message.handler;

import message.services.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Component
public class WebSocketHandler extends TextWebSocketHandler {

    private final Logger LOGGER = Logger.getLogger(WebSocketHandler.class.getName());

    @Autowired
    private final TicketService ticketService;

    private final Map<String, WebSocketSession> sessions;

    public WebSocketHandler(TicketService ticketService){
        this.ticketService = ticketService;
        sessions = new ConcurrentHashMap<>();
    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) {

        LOGGER.info("[afterConnectionEstablished] session id "+ session.getId());

        Optional<String> ticket = ticketOf(session);
        if(ticket.isEmpty() || ticket.get().isBlank()){
            LOGGER.warning("Session "+ session.getId() + "without ticket");
            close(session, CloseStatus.POLICY_VIOLATION);
            return;
        }

        Optional<String> userId = ticketService.getUserIdByTicket(ticket.get());
        if(userId.isEmpty()){
            LOGGER.warning("session "+session.getId() + " with invalid ticket");
            close(session, CloseStatus.POLICY_VIOLATION);
            return;
        }

        sessions.put(userId.get(), session);

        LOGGER.info("session " + session.getId() + " was bind to user  "+userId.get());
    }

    private void close(WebSocketSession session, CloseStatus status){
        try {
            session.close(status);
        } catch (IOException e){
                e.printStackTrace();
            }
    }

    private Optional<String> ticketOf(WebSocketSession session) {
        return Optional
                .ofNullable(session.getUri())
                .map(UriComponentsBuilder::fromUri)
                .map(UriComponentsBuilder::build)
                .map(UriComponents::getQueryParams)
                .map(it -> it.get("ticket"))
                .flatMap(it -> it.stream().findFirst())
                .map(String::trim);
    }


    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

        LOGGER.info("[handleTextMessage] message "+ message.getPayload());

/*
        new Timer().scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    session.sendMessage(new TextMessage("Ola " + UUID.randomUUID()));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
          }, 2000L, 2000L
        );
        */

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        LOGGER.info("[afterConnectionClosed] session id "+ session.getId());
    }
}
