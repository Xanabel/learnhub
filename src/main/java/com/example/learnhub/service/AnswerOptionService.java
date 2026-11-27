package com.example.learnhub.service;

import com.example.learnhub.entity.AnswerOption;
import com.example.learnhub.entity.Question;
import com.example.learnhub.repository.AnswerOptionRepository;
import com.example.learnhub.repository.QuestionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AnswerOptionService {

    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;

    public AnswerOptionService(
            AnswerOptionRepository answerOptionRepository,
            QuestionRepository questionRepository
    ) {
        this.answerOptionRepository = answerOptionRepository;
        this.questionRepository = questionRepository;
    }

    @Transactional
    public AnswerOptionDto createAnswerOption(
            Long questionId,
            String optionText,
            boolean correct,
            Integer orderIndex
    ) {
        Question question = findQuestion(questionId);

        checkOrder(questionId, orderIndex, null);
        checkCorrectAnswer(questionId, correct, null);

        AnswerOption option = new AnswerOption(
                optionText,
                correct,
                orderIndex,
                question
        );

        return toDto(answerOptionRepository.save(option));
    }

    @Transactional(readOnly = true)
    public List<AnswerOptionDto> getOptionsByQuestion(
            Long questionId
    ) {
        findQuestion(questionId);

        return answerOptionRepository
                .findByQuestionIdOrderByOrderIndexAsc(questionId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public AnswerOptionDto getOptionById(Long id) {
        return toDto(findOption(id));
    }

    @Transactional
    public AnswerOptionDto updateAnswerOption(
            Long id,
            String optionText,
            boolean correct,
            Integer orderIndex
    ) {
        AnswerOption option = findOption(id);

        Long questionId = option.getQuestion().getId();

        checkOrder(questionId, orderIndex, id);
        checkCorrectAnswer(questionId, correct, id);

        option.setOptionText(optionText);
        option.setCorrect(correct);
        option.setOrderIndex(orderIndex);

        return toDto(answerOptionRepository.save(option));
    }

    @Transactional
    public void deleteAnswerOption(Long id) {
        AnswerOption option = findOption(id);
        answerOptionRepository.delete(option);
    }

    private Question findQuestion(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Вопрос не найден: " + id
                ));
    }

    private AnswerOption findOption(Long id) {
        return answerOptionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Вариант ответа не найден: " + id
                ));
    }

    private void checkOrder(
            Long questionId,
            Integer orderIndex,
            Long currentId
    ) {
        answerOptionRepository
                .findByQuestionIdAndOrderIndex(
                        questionId,
                        orderIndex
                )
                .filter(existing ->
                        !existing.getId().equals(currentId)
                )
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Вариант с таким номером уже существует"
                    );
                });
    }

    private void checkCorrectAnswer(
            Long questionId,
            boolean correct,
            Long currentId
    ) {
        if (!correct) {
            return;
        }

        answerOptionRepository
                .findByQuestionIdAndCorrectTrue(questionId)
                .filter(existing ->
                        !existing.getId().equals(currentId)
                )
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "У вопроса уже есть правильный ответ"
                    );
                });
    }

    private AnswerOptionDto toDto(AnswerOption option) {
        return new AnswerOptionDto(
                option.getId(),
                option.getOptionText(),
                option.isCorrect(),
                option.getOrderIndex(),
                option.getQuestion().getId()
        );
    }

    public record AnswerOptionDto(
            Long id,
            String optionText,
            boolean correct,
            Integer orderIndex,
            Long questionId
    ) {
    }
}

