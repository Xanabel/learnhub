package com.example.learnhub.config;

import com.example.learnhub.entity.AnswerOption;
import com.example.learnhub.entity.Assignment;
import com.example.learnhub.entity.Category;
import com.example.learnhub.entity.Course;
import com.example.learnhub.entity.CourseReview;
import com.example.learnhub.entity.Enrollment;
import com.example.learnhub.entity.Lesson;
import com.example.learnhub.entity.Module;
import com.example.learnhub.entity.Profile;
import com.example.learnhub.entity.Question;
import com.example.learnhub.entity.Quiz;
import com.example.learnhub.entity.QuizAnswer;
import com.example.learnhub.entity.QuizSubmission;
import com.example.learnhub.entity.Submission;
import com.example.learnhub.entity.Tag;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.UserRole;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@org.springframework.context.annotation.Profile("demo")
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(DemoDataInitializer.class);

    private final EntityManager entityManager;

    public DemoDataInitializer(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Long userCount = entityManager.createQuery(
                "SELECT COUNT(u) FROM User u", Long.class
        ).getSingleResult();

        Long categoryCount = entityManager.createQuery(
                "SELECT COUNT(c) FROM Category c", Long.class
        ).getSingleResult();

        if (userCount > 0 || categoryCount > 0) {
            log.info("Existing database detected. Demo data skipped.");
            return;
        }

        User ivan = new User(
                "Ivan Petrov",
                "ivan.petrov@example.com",
                UserRole.STUDENT
        );

        User anna = new User(
                "Anna Smirnova",
                "anna.teacher@example.com",
                UserRole.TEACHER
        );

        User petr = new User(
                "Petr Sidorov",
                "petr.sidorov@example.com",
                UserRole.STUDENT
        );

        entityManager.persist(ivan);
        entityManager.persist(anna);
        entityManager.persist(petr);

        Profile profile = new Profile(
                anna,
                "Java developer and programming teacher",
                "+1234567890",
                "https://example.com/avatar.jpg"
        );
        entityManager.persist(profile);

        Category category = new Category(
                "Programming",
                "Programming and software development courses"
        );
        entityManager.persist(category);

        Course course = new Course(
                "Java Fundamentals",
                "Introduction to Java programming",
                category,
                anna
        );
        entityManager.persist(course);

        Module module = new Module(
                "Introduction to Java",
                "Java basics, syntax and first programs",
                1,
                course
        );
        entityManager.persist(module);

        Lesson lesson = new Lesson(
                "Hello World in Java",
                "Learn how to write your first Java program.",
                "https://example.com/java-intro",
                1,
                module
        );
        entityManager.persist(lesson);

        Enrollment enrollment = new Enrollment(petr, course);
        entityManager.persist(enrollment);

        Assignment assignment = new Assignment(
                "Write Your First Java Program",
                "Create a Java program that prints Hello World.",
                LocalDateTime.now().plusDays(30),
                100,
                course
        );
        entityManager.persist(assignment);

        Submission submission = new Submission(
                assignment,
                petr,
                "public class Main { public static void main(String[] args) { System.out.println(\"Hello World\"); } }"
        );
        submission.setScore(95);
        submission.setFeedback(
                "Excellent work! Your first Java program is correct."
        );
        submission.setGradedAt(LocalDateTime.now());
        entityManager.persist(submission);

        Quiz quiz = new Quiz(
                "Java Basics Test",
                "Test your basic Java knowledge",
                70,
                module
        );
        entityManager.persist(quiz);

        Question question = new Question(
                "What is Java?",
                1,
                quiz
        );
        entityManager.persist(question);

        AnswerOption correctOption = new AnswerOption(
                "A programming language",
                true,
                1,
                question
        );

        AnswerOption secondOption = new AnswerOption(
                "A database system",
                false,
                2,
                question
        );

        AnswerOption thirdOption = new AnswerOption(
                "An operating system",
                false,
                3,
                question
        );

        entityManager.persist(correctOption);
        entityManager.persist(secondOption);
        entityManager.persist(thirdOption);

        QuizSubmission quizSubmission = new QuizSubmission(quiz, petr);
        quizSubmission.setTotalQuestions(1);
        quizSubmission.setCorrectCount(1);
        quizSubmission.setScorePercentage(100);
        quizSubmission.setPassed(true);

        QuizAnswer quizAnswer = new QuizAnswer(
                question,
                correctOption,
                true
        );

        quizSubmission.addAnswer(quizAnswer);
        entityManager.persist(quizSubmission);

        Tag javaTag = new Tag("Java");
        Tag programmingTag = new Tag("Programming");
        Tag beginnerTag = new Tag("Beginner");

        entityManager.persist(javaTag);
        entityManager.persist(programmingTag);
        entityManager.persist(beginnerTag);

        course.addTag(javaTag);
        course.addTag(programmingTag);
        course.addTag(beginnerTag);

        CourseReview review = new CourseReview(
                petr,
                course,
                5,
                "Excellent Java course! The lessons are clear and easy to understand."
        );
        entityManager.persist(review);

        log.info("LearnHub demo data created successfully.");
    }
}
