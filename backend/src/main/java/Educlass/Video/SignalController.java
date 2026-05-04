package Educlass.Video;


import java.util.*;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SignalController {
        private final SimpMessagingTemplate messagingTemplate;

    public SignalController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/signal")
    public void signal(@Payload Map<String, Object> message) {
        String room = (String) message.get("room");
        String sender = (String) message.get("sender"); 
        System.out.println();
    System.out.println("i am inside the single Controller"+message);
    System.out.println();
        // Forward message ONLY to the room topic
        messagingTemplate.convertAndSend(
                "/topic/room/" + room,
                message
        );
    }
    @MessageMapping("/chat")
public void chat(@Payload Map<String, String> message) {

    String room = message.get("room");

    messagingTemplate.convertAndSend(
        "/topic/room/" + room + "/chat",
        message
    );
}

@MessageMapping("/quiz")
public void quiz(@Payload Map<String,Object> message){

    String room = (String) message.get("room");
    System.out.println();
    System.out.println("i am in the main function");
    System.out.println();
    messagingTemplate.convertAndSend(
        "/topic/room/" + room + "/quiz",
        message
    );
}



}

