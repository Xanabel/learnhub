package com.example.learnhub.service;

import com.example.learnhub.entity.Assignment;
import com.example.learnhub.entity.Submission;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import com.example.learnhub.repository.AssignmentRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.repository.SubmissionRepository;
import com.example.learnhub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public SubmissionService(
            SubmissionRepository submissionRepository,
            AssignmentRepository assignmentRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository
    ) {
        this.submissionRepository = submissionRepository;
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public SubmissionDto submitAssignment(
            Long assignmentId,
            Long studentId,
            String content
    ) {
        Assignment assignment = findAssignment(assignmentId);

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

        Long courseId = assignment.getCourse().getId();

        if (!enrollmentRepository.existsByStudentIdAndCourseId(
                studentId,
                courseId
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Студент не записан на этот курс"
            );
        }

        if (submissionRepository.existsByAssignmentIdAndStudentId(
                assignmentId,
                studentId
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Решение этого задания уже отправлено"
            );
        }

        if (LocalDateTime.now().isAfter(assignment.getDueAt())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Срок сдачи задания истёк"
            );
        }

        Submission submission = new Submission(
                assignment,
                student,
                content
        );

        return toDto(submissionRepository.saveAndFlush(submission));
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> getSubmissionsByAssignment(
            Long assignmentId
    ) {
        findAssignment(assignmentId);

        return submissionRepository
                .findByAssignmentIdOrderBySubmittedAtDesc(assignmentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> getSubmissionsByStudent(
            Long studentId
    ) {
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
    public SubmissionDto getSubmissionById(Long id) {
        return toDto(findSubmission(id));
    }

    @Transactional
    public SubmissionDto gradeSubmission(
            Long submissionId,
            Long teacherId,
            Integer score,
            String feedback
    ) {
        Submission submission = findSubmission(submissionId);

        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Преподаватель не найден: " + teacherId
                ));

        if (teacher.getRole() != UserRole.TEACHER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Пользователь не является преподавателем"
            );
        }

        Long courseTeacherId = submission
                .getAssignment()
                .getCourse()
                .getTeacher()
                .getId();

        if (!courseTeacherId.equals(teacherId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Этот преподаватель не ведёт данный курс"
            );
        }

        Integer maxScore = submission
                .getAssignment()
                .getMaxScore();

        if (score < 0 || score > maxScore) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Оценка должна быть от 0 до " + maxScore
            );
        }

        submission.setScore(score);
        submission.setFeedback(feedback);
        submission.setGradedAt(LocalDateTime.now());

        return toDto(submissionRepository.save(submission));
    }

    private Assignment findAssignment(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Задание не найдено: " + id
                ));
    }

    private Submission findSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Решение не найдено: " + id
                ));
    }

    private SubmissionDto toDto(Submission submission) {
        return new SubmissionDto(
                submission.getId(),
                submission.getAssignment().getId(),
                submission.getAssignment().getTitle(),
                submission.getStudent().getId(),
                submission.getStudent().getName(),
                submission.getContent(),
                submission.getSubmittedAt(),
                submission.getScore(),
                submission.getFeedback(),
                submission.getGradedAt()
        );
    }

    public record SubmissionDto(
            Long id,
            Long assignmentId,
            String assignmentTitle,
            Long studentId,
            String studentName,
            String content,
            LocalDateTime submittedAt,
            Integer score,
            String feedback,
            LocalDateTime gradedAt
    ) {
    }
}

