package com.devai.aichatbot.controller;

import com.devai.aichatbot.model.ChatSession;
import com.devai.aichatbot.service.ChatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // home page - empty chat, sidebar shows all sessions
    @GetMapping("/")
    public String home(Model model) {
        List<ChatSession> sessions =
            chatService.getAllSessions();
        model.addAttribute("sessions", sessions);
        model.addAttribute("current", null);
        return "chat";
    }

    // click sidebar item - open that session
    @GetMapping("/session/{id}")
    public String openSession(@PathVariable Long id,
                              Model model) {
        ChatSession current = chatService.getSession(id);
        List<ChatSession> sessions =
            chatService.getAllSessions();
        model.addAttribute("sessions", sessions);
        model.addAttribute("current", current);
        return "chat";
    }

    // send new message
    @PostMapping("/chat")
    public String chat(@RequestParam String message,
                       Model model) {
        // ask AI and save to MySQL
        ChatSession current = chatService.askAI(message);

        // reload all sessions for sidebar
        List<ChatSession> sessions =
            chatService.getAllSessions();
        model.addAttribute("sessions", sessions);
        model.addAttribute("current", current);
        return "chat";
    }
    
    
    
    
    
    
    @PostMapping("/chat/delete/{id}")
    public String deleteChat(@PathVariable Long id) {
        chatService.deleteConversation(id);
        return "redirect:/";
    }
}