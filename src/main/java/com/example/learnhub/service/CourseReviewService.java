package com.example.learnhub.service;

import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.CourseReview;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.CourseReviewRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import com.example.learnhub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CourseReviewService {

    private final CourseReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseReviewService(
            CourseReviewRepository reviewRepository,
            CourseRepository courseRepository,
            UserRepository userRepository,
            EnrollmentRepository enrollmentRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public CourseReviewDto createReview(
            Long courseId,
            Long studentId,
            Integer rating,
            String reviewText
    ) {
        Course course = findCourse(courseId);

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

        if (!enrollmentRepository.existsByStudentIdAndCourseId(
                studentId,
                courseId
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Студент не записан на этот курс"
            );
        }

        if (reviewRepository.existsByStudentIdAndCourseId(
                studentId,
                courseId
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Студент уже оставил отзыв на этот курс"
            );
        }

        CourseReview review = new CourseReview(
                student,
                course,
                rating,
                reviewText
        );

        return toDto(reviewRepository.saveAndFlush(review));
    }

    @Transactional(readOnly = true)
    public List<CourseReviewDto> getReviewsByCourse(Long courseId) {
        findCourse(courseId);

        return reviewRepository
                .findByCourseIdOrderByIdDesc(courseId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseReviewDto> getReviewsByStudent(Long studentId) {
        if (!userRepository.existsById(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Студент не найден: " + studentId
            );
        }

        return reviewRepository
                .findByStudentIdOrderByIdDesc(studentId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseReviewDto getReviewById(Long id) {
        return toDto(findReview(id));
    }

    @Transactional
    public CourseReviewDto updateReview(
            Long id,
            Long studentId,
            Integer rating,
            String reviewText
    ) {
        CourseReview review = findReview(id);

        checkAuthor(review, studentId);

        review.setRating(rating);
        review.setReviewText(reviewText);

        return toDto(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(Long id, Long studentId) {
        CourseReview review = findReview(id);

        checkAuthor(review, studentId);

        reviewRepository.delete(review);
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Курс не найден: " + id
                ));
    }

    private CourseReview findReview(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Отзыв не найден: " + id
                ));
    }

    private void checkAuthor(
            CourseReview review,
            Long studentId
    ) {
        if (!review.getStudent().getId().equals(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Изменять отзыв может только его автор"
            );
        }
    }

    private CourseReviewDto toDto(CourseReview review) {
        return new CourseReviewDto(
                review.getId(),
                review.getStudent().getId(),
                review.getStudent().getName(),
                review.getCourse().getId(),
                review.getCourse().getTitle(),
                review.getRating(),
                review.getReviewText(),
                review.getCreatedAt()
        );
    }

    public record CourseReviewDto(
            Long id,
            Long studentId,
            String studentName,
            Long courseId,
            String courseTitle,
            Integer rating,
            String reviewText,
            LocalDateTime createdAt
    ) {
    }
}
