package com.chat.chatting.chat.webSocket;

import com.chat.chatting.chat.webSocket.bean.MessageDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketHandler extends TextWebSocketHandler {
    private final ObjectMapper mapper;

    //소켓 세션 저장 set
    private final Set<WebSocketSession> sessions = new HashSet<>();
    //채팅방 id와 소켓 세션을 저장할 map
    private final Map<Long, Set<WebSocketSession>> chatRoomSessionMap = new HashMap<>();

    //소켓 연결 확인
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception{
        String username = (String) session.getAttributes().get("username");

        //자동 연결 메서드 stub
        log.info("웹소켓{} 연결됨",  username);
        sessions.add(session);
        session.sendMessage(new TextMessage(mapper.writeValueAsString(
                Map.of("messageType", "INFO", "message", username + "님 연결됨")
        )));    }

    //소켓 메세지 처리
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception{
        //클라이언트로부터 받은 메세지를 chatMessageDTO로 변환
        MessageDTO messageDTO = mapper.readValue(message.getPayload(), MessageDTO.class);
        log.info("payload: {}",message.getPayload());

        //메세지 타입에 따른 처리
        if(messageDTO.getMessageType() == MessageDTO.MessageType.JOIN){
            //입장
            chatRoomSessionMap.computeIfAbsent(messageDTO.getChatRoomId(), s->new HashSet<>()).add(session);
            messageDTO.setMessage("님이 입장하셨습니다.");
        }else if (messageDTO.getMessageType() == MessageDTO.MessageType.LEAVE) {
            // 퇴장 처리
            chatRoomSessionMap.get(messageDTO.getChatRoomId()).remove(session);
            messageDTO.setMessage("님이 퇴장하셨습니다.");

        }

        // 채팅 메세지 전송
        for(WebSocketSession webSocketSession : chatRoomSessionMap.get(messageDTO.getChatRoomId())){
            webSocketSession.sendMessage(new TextMessage(mapper.writeValueAsString(messageDTO)));
        }
    }

    //소켓연결 종료
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status)throws Exception{
        //자동 실행
        log.info("웹소켓{} 연결끊김", session.getId());
        sessions.remove(session);
        session.sendMessage(new TextMessage("웹소켓 연결 종료"));
    }
}