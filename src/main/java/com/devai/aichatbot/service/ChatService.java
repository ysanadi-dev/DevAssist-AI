
package com.devai.aichatbot.service;

import com.devai.aichatbot.model.ChatSession;
import com.devai.aichatbot.repository.ChatSessionRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ChatService {

    private final OllamaService ollamaService;
    private final ChatSessionRepository repository;

    public ChatService(OllamaService ollamaService,
                       ChatSessionRepository repository) {
        this.ollamaService = ollamaService;
        this.repository = repository;
    }

    public ChatSession askAI(String question) {

        // save question to MySQL first
        ChatSession session = new ChatSession(question);
        session = repository.save(session);

        // build fresh prompt - NO history sent to Ollama
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a code-only assistant.\n");
        prompt.append("RULES:\n");
        prompt.append("1. Output ONLY raw code\n");
        prompt.append("2. NO comments\n");
        prompt.append("3. NO explanation\n");
        prompt.append("4. NO extra text\n");
        prompt.append("5. ONLY the code block\n\n");
        prompt.append("Write code for: ").append(question);

        // get AI answer
        String answer = ollamaService.generateResponse(prompt.toString());
        String cleanAnswer = removeComments(answer);

        // save answer to same MySQL row
        session.setAnswer(cleanAnswer);
        repository.save(session);

        return session;
    }

    // get all sessions for sidebar
    public List<ChatSession> getAllSessions() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    
    
    
    // get one session by id for opening
    public ChatSession getSession(Long id) {
        return repository.findById(id).orElse(null);
    }
    
    
    
    public void deleteConversation(Long id) {
        repository.deleteById(id);
    }

    private String removeComments(String code) {
        code = code.replaceAll("//[^\n]*", "");
        code = code.replaceAll(
            "/\\*[^*]*\\*+(?:[^/*][^*]*\\*+)*/", "");
        code = code.replaceAll(
            "(?m)^\\s*$[\n\r]{1,}", "\n");
        return code.trim();
    }
}