package com.litanocg.digitalcourse.repositories;

import com.litanocg.digitalcourse.entities.Course;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;

@Repository
public interface CourseRepository extends ReactiveCrudRepository<Course, Long> {
    @Query("""
        SELECT c.CourseID, c.CourseName, c.CoursePrice, c.CourseDiscount,
               c.CourseDescription, c.CategoryID, c.CourseImageUrl,
               c.CreatedAt, c.UpdatedAt, c.StatusRegistry, c.StatusUpdatedAt
        FROM dbo.courses c
        WHERE (:courseName IS NULL OR c.CourseName LIKE :courseName)
          AND (:coursePrice IS NULL OR c.CoursePrice = :coursePrice)
          AND (:courseDiscount IS NULL OR c.CourseDiscount = :courseDiscount)
        """)
    Flux<Course> searchCourses(
            @Param("courseName") String courseName,
            @Param("coursePrice") BigDecimal coursePrice,
            @Param("courseDiscount") BigDecimal courseDiscount
    );

}
