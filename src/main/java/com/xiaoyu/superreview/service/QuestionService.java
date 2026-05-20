package com.xiaoyu.superreview.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xiaoyu.superreview.model.Question;
import com.xiaoyu.superreview.model.enums.Difficulty;
import com.xiaoyu.superreview.model.enums.QuestionType;
import com.xiaoyu.superreview.repository.QuestionRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class QuestionService {

    private final QuestionRepository questionRepo;
    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    private final WrongAnswerService wrongAnswerService;
    private final ObjectMapper objectMapper;

    public QuestionService(QuestionRepository questionRepo, VectorStore vectorStore,
                           ChatClient chatClient, WrongAnswerService wrongAnswerService,
                           ObjectMapper objectMapper) {
        this.questionRepo = questionRepo;
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
        this.wrongAnswerService = wrongAnswerService;
        this.objectMapper = objectMapper;
    }

    public List<Question> generate(Long knowledgeBaseId, int count, List<QuestionType> types, Difficulty difficulty) {
        // First, retrieve relevant content from vector store
        var searchResults = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("key concepts and important knowledge points")
                        .topK(10)
                        .filterExpression("knowledge_base_id == '" + knowledgeBaseId + "'")
                        .build());

        StringBuilder context = new StringBuilder();
        for (var doc : searchResults) {
            context.append(doc.getText()).append("\n\n");
        }

        String typesStr = types.stream().map(this::typeToChinese).reduce((a, b) -> a + "、" + b).orElse("选择题");

        String prompt = String.format("""
                你是一个专业的出题老师。根据以下教材内容，生成%d道题目。
                题目类型：%s
                难度：%s

                要求：
                - 选择题（SINGLE_CHOICE/MULTI_CHOICE）需要提供4个选项
                - 简答题（SHORT_ANSWER）不需要选项
                - 每道题都要有正确答案和详细解析
                - 严格返回JSON数组格式，不要包含任何其他文字

                返回格式示例：
                [{"type":"SINGLE_CHOICE","difficulty":"MEDIUM","content":"题目标题","options":["A.选项1","B.选项2","C.选项3","D.选项4"],"answer":"A","explanation":"解析内容"}]

                教材内容：
                %s
                """, count, typesStr, difficulty.name(), context.toString());

        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return parseAndSaveQuestions(knowledgeBaseId, response);
    }

    private String typeToChinese(QuestionType type) {
        return switch (type) {
            case SINGLE_CHOICE -> "单选题";
            case MULTI_CHOICE -> "多选题";
            case SHORT_ANSWER -> "简答题";
        };
    }

    @SuppressWarnings("unchecked")
    private List<Question> parseAndSaveQuestions(Long knowledgeBaseId, String response) {
        List<Question> questions = new ArrayList<>();
        try {
            // Extract JSON array from response (AI may wrap in markdown)
            String json = response.trim();
            if (json.startsWith("```")) {
                json = json.replaceAll("```json?\\s*", "").replaceAll("```\\s*", "");
            }

            List<Map<String, Object>> items = objectMapper.readValue(json, List.class);
            for (Map<String, Object> item : items) {
                Question q = new Question();
                q.setKnowledgeBaseId(knowledgeBaseId);
                q.setType(QuestionType.valueOf((String) item.get("type")));
                q.setDifficulty(Difficulty.valueOf((String) item.get("difficulty")));
                q.setContent((String) item.get("content"));
                q.setAnswer((String) item.get("answer"));
                q.setExplanation((String) item.get("explanation"));

                Object options = item.get("options");
                if (options != null) {
                    q.setOptions(objectMapper.writeValueAsString(options));
                }

                questions.add(questionRepo.save(q));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse AI-generated questions: " + e.getMessage() +
                    "\nResponse: " + response, e);
        }
        return questions;
    }

    public List<Question> listByKnowledgeBase(Long knowledgeBaseId) {
        return questionRepo.findByKnowledgeBaseId(knowledgeBaseId);
    }

    public Map<String, Object> checkAnswer(Long questionId, String userAnswer) {
        Question question = questionRepo.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found: " + questionId));

        boolean isCorrect = judgeAnswer(question, userAnswer);

        // Auto-record wrong answer
        if (!isCorrect) {
            wrongAnswerService.recordWrongAnswer(questionId, userAnswer);
        }

        return Map.of(
                "correct", isCorrect,
                "correctAnswer", question.getAnswer(),
                "explanation", question.getExplanation() != null ? question.getExplanation() : ""
        );
    }

    private boolean judgeAnswer(Question question, String userAnswer) {
        return switch (question.getType()) {
            case SINGLE_CHOICE, MULTI_CHOICE -> {
                String expected = question.getAnswer().trim().toUpperCase();
                String actual = userAnswer.trim().toUpperCase();
                yield expected.equals(actual);
            }
            case SHORT_ANSWER -> {
                // Use fuzzy match for short answers
                String expected = question.getAnswer().trim().toLowerCase();
                String actual = userAnswer.trim().toLowerCase();
                yield expected.contains(actual) || actual.contains(expected);
            }
        };
    }
}
