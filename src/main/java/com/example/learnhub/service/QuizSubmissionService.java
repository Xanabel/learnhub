package com.example.learnhub.service;

import com.example.learnhub.entity.AnswerOption;
import com.example.learnhub.entity.Question;
import com.example.learnhub.entity.Quiz;
import com.example.learnhub.entity.QuizAnswer;
import com.example.learnhub.entity.QuizSubmission;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import com.example.learnhub.repository.AnswerOptionRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.repository.QuestionRepository;
import com.example.learnhub.repository.QuizRepository;
import com.example.learnhub.repository.QuizSubmissionRepository;
import com.example.learnhub.repository.UserRepository;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuizSubmissionService {

    private final QuizSubmissionRepository submissionRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public QuizSubmissionService(
            QuizSubmissionRepository submissionRepository,
            QuizRepository quizRepository,
            QuestionRepository questionRepository,
            AnswerOptionRepository answerOptionRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository
    ) {
        this.submissionRepository = submissionRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(readOnly = true)
    public QuizViewDto getQuizForStudent(Long quizId) {
        Quiz quiz = findQuiz(quizId);

        List<QuestionViewDto> questions = questionRepository
                .findByQuizIdOrderByOrderIndexAsc(quizId)
                .stream()
                .map(question -> new QuestionViewDto(
                        question.getId(),
                        question.getQuestionText(),
                        question.getOrderIndex(),
                        answerOptionRepository
                                .findByQuestionIdOrderByOrderIndexAsc(
                                        question.getId()
                                )
                                .stream()
                                .map(option -> new OptionViewDto(
                                        option.getId(),
                                        option.getOptionText(),
                                        option.getOrderIndex()
                                ))
                                .toList()
                ))
                .toList();

        return new QuizViewDto(
                quiz.getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getPassingScore(),
                questions
        );
    }

    @Transactional
    public QuizResultDto submitQuiz(
            Long quizId,
            Long studentId,
            List<AnswerSelection> submittedAnswers
    ) {
        Quiz quiz = findQuiz(quizId);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Студент не найден: " + studentId
                ));

        if (student.getRole() != UserRole.STUDENT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Пользователь не является студентом"
            );
        }

        Long courseId = quiz.getModule().getCourse().getId();

        if (!enrollmentRepository.existsByStudentIdAndCourseId(
                studentId,
                courseId
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Студент не записан на курс"
            );
        }

        if (submissionRepository.existsByQuizIdAndStudentId(
                quizId,
                studentId
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Студент уже проходил этот тест"
            );
        }

        List<Question> questions = questionRepository
                .findByQuizIdOrderByOrderIndexAsc(quizId);

        if (questions.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "В тесте нет вопросов"
            );
        }

        Map<Long, Long> selectedOptions = new HashMap<>();

        for (AnswerSelection answer : submittedAnswers) {
            if (selectedOptions.putIfAbsent(
                    answer.questionId(),
                    answer.optionId()
            ) != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Один вопрос указан несколько раз"
                );
            }
        }

        if (selectedOptions.size() != questions.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Необходимо ответить на все вопросы"
            );
        }

        QuizSubmission submission = new QuizSubmission(
                quiz,
                student
        );

        int correctCount = 0;

        for (Question question : questions) {
            Long selectedOptionId = selectedOptions.get(
                    question.getId()
            );

            if (selectedOptionId == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Ответ на вопрос не найден: " + question.getId()
                );
            }

            List<AnswerOption> options = answerOptionRepository
                    .findByQuestionIdOrderByOrderIndexAsc(
                            question.getId()
                    );

            long correctOptionsCount = options.stream()
                    .filter(AnswerOption::isCorrect)
                    .count();

            if (options.size() < 2 || correctOptionsCount != 1) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Вопрос ещё не готов к тестированию: "
                                + question.getId()
                );
            }

            AnswerOption selectedOption = options.stream()
                    .filter(option ->
                            option.getId().equals(selectedOptionId)
                    )
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Выбранный вариант не принадлежит вопросу: "
                                    + question.getId()
                    ));

            boolean correct = selectedOption.isCorrect();

            if (correct) {
                correctCount++;
            }

            QuizAnswer answer = new QuizAnswer(
                    question,
                    selectedOption,
                    correct
            );

            submission.addAnswer(answer);
        }

        int percentage = (int) Math.round(
                correctCount * 100.0 / questions.size()
        );

        submission.setTotalQuestions(questions.size());
        submission.setCorrectCount(correctCount);
        submission.setScorePercentage(percentage);
        submission.setPassed(
                percentage >= quiz.getPassingScore()
        );

        return toDto(submissionRepository.saveAndFlush(submission));
    }

    @Transactional(readOnly = true)
    public QuizResultDto getSubmissionById(Long id) {
        QuizSubmission submission = submissionRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Результат теста не найден: " + id
                ));

        return toDto(submission);
    }

    @Transactional(readOnly = true)
    public List<QuizResultDto> getStudentResults(Long studentId) {
        if (!userRepository.existsById(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Студент не найден: " + studentId
            );
        }

        return submissionRepository
                .findByStudentIdOrderBySubmittedAtDesc(studentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuizResultDto> getQuizResults(Long quizId) {
        findQuiz(quizId);

        return submissionRepository
                .findByQuizIdOrderBySubmittedAtDesc(quizId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private Quiz findQuiz(Long quizId) {
        return quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Тест не найден: " + quizId
                ));
    }

    private QuizResultDto toDto(QuizSubmission submission) {
        List<AnswerResultDto> answers = submission
                .getAnswers()
                .stream()
                .map(answer -> new AnswerResultDto(
                        answer.getQuestion().getId(),
                        answer.getSelectedOption().getId(),
                        answer.isCorrect()
                ))
                .toList();

        return new QuizResultDto(
                submission.getId(),
                submission.getQuiz().getId(),
                submission.getQuiz().getTitle(),
                submission.getStudent().getId(),
                submission.getStudent().getName(),
                submission.getTotalQuestions(),
                submission.getCorrectCount(),
                submission.getScorePercentage(),
                submission.isPassed(),
                submission.getSubmittedAt(),
                answers
        );
    }

    public record AnswerSelection(
            @NotNull @Positive Long questionId,
            @NotNull @Positive Long optionId
    ) {
    }

    public record OptionViewDto(
            Long id,
            String optionText,
            Integer orderIndex
    ) {
    }

    public record QuestionViewDto(
            Long id,
            String questionText,
            Integer orderIndex,
            List<OptionViewDto> options
    ) {
    }

    public record QuizViewDto(
            Long id,
            String title,
            String description,
            Integer passingScore,
            List<QuestionViewDto> questions
    ) {
    }

    public record AnswerResultDto(
            Long questionId,
            Long selectedOptionId,
            boolean correct
    ) {
    }

    public record QuizResultDto(
            Long id,
            Long quizId,
            String quizTitle,
            Long studentId,
            String studentName,
            Integer totalQuestions,
            Integer correctCount,
            Integer scorePercentage,
            boolean passed,
            LocalDateTime submittedAt,
            List<AnswerResultDto> answers
    ) {
    }
}
