package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.entities.Course;
import com.litanocg.digitalcourse.entities.dtos.CourseDTO;
import com.litanocg.digitalcourse.entities.dtos.CourseFilterDto;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.mappers.CourseMapper;
import com.litanocg.digitalcourse.exception.UserNotFoundException;
import com.litanocg.digitalcourse.repositories.CategoryRepository;
import com.litanocg.digitalcourse.repositories.CourseRepository;
import com.litanocg.digitalcourse.utils.ImageUrlDefault;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Slf4j
@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private final CourseMapper courseMapper = CourseMapper.INSTANCE;

    public Flux<Course> getAllCourses() {
        return courseRepository.findAll();//.map(courseMapper::toDTO);
    }

    public Mono<CourseDTO> getCourseById(Long id) {
        return courseRepository.findById(id).map(courseMapper::toDTO);
    }

    public Mono<CourseDTO> createCourse(CourseDTO courseDTO) {
        return categoryRepository.existsById(courseDTO.getCategoryID())
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría especificada no existe."));
                    }

                    Course course = courseMapper.toEntity(courseDTO);

                    if(course.getCourseImageUrl() == null || course.getCourseImageUrl().isBlank()){
                        course.setCourseImageUrl(ImageUrlDefault.defaultCourseImage);
                    }
                    return courseRepository.save(course).map(courseMapper::toDTO);
                });
    }

    public Mono<CourseDTO> updateCourse(Long id, CourseDTO courseDTO) {
        return courseRepository.findById(id)
                .flatMap(existingCourse -> {
                    existingCourse.setCourseName(courseDTO.getCourseName());
                    existingCourse.setCourseDescription(courseDTO.getCourseDescription());
                    existingCourse.setCoursePrice(courseDTO.getCoursePrice());
                    existingCourse.setCourseDiscount(courseDTO.getCourseDiscount());
                    existingCourse.setCourseImageUrl(courseDTO.getCourseImageUrl());
                    return courseRepository.save(existingCourse).map(courseMapper::toDTO);
                });
    }

    public Mono<MessageResponse> deleteCourse(Long id) {
        return courseRepository.findById(id)
                .flatMap(category ->
                        courseRepository.delete(category)
                                .thenReturn(new MessageResponse("El curso fue eliminada correctamente"))
                )
                .switchIfEmpty(Mono.defer(() -> Mono.just(new MessageResponse("El curso con ID " + id + " no existe"))));
    }

    public Flux<CourseDTO> courseFilterByQueryParams(CourseFilterDto filter) {

        log.info("Filtros de búsqueda: {}", filter);
        String name = filter.getCourseName();
        if (name != null && !name.isBlank()) {
            name = "%" + name.trim() + "%";
        }
        String coursePriceStr = filter.getCoursePrice();
        String courseDiscountStr = filter.getCourseDiscount();
        BigDecimal price = (coursePriceStr == null || coursePriceStr.isBlank()) ? null : new BigDecimal(coursePriceStr);
        BigDecimal discount = (courseDiscountStr == null || courseDiscountStr.isBlank()) ? null : new BigDecimal(courseDiscountStr);
        System.out.println("price = " + price + " discount = " + discount + " courseName = " + filter.getCourseName());
        return courseRepository.searchCourses(name, price, discount)
                .map(courseMapper::toDTO);
    }

    public Mono<CourseDTO> updateCourseImage(Long id, String imageUrl) {
        return courseRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("Course not found for id: " + id)))
                .flatMap(course -> {
                    course.setCourseImageUrl(imageUrl);
                    return courseRepository.save(course)
                            .map(courseMapper::toDTO);
                });
    }


}