package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.cloudinary.services.CloudinaryService;
import com.litanocg.digitalcourse.entities.Course;
import com.litanocg.digitalcourse.entities.dtos.CourseDTO;
import com.litanocg.digitalcourse.entities.dtos.CourseFilterDto;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.dtos.UserDTO;
import com.litanocg.digitalcourse.services.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Validated
@RestController
@RequestMapping({"/courses"})
public class CoursesController {

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private CourseService courseService;

    @GetMapping
    public Flux<Course> getAllCourses() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{id}")
    public Mono<CourseDTO> getCourseById(@PathVariable Long id){
        return courseService.getCourseById(id);
    }

    @PostMapping
    public Mono<CourseDTO> createCourse(@Validated @RequestBody CourseDTO course){
        return courseService.createCourse(course);
    }

    @PutMapping("/{id}")
    public Mono<CourseDTO> updateCourse(@PathVariable Long id, @RequestBody CourseDTO course){
        return courseService.updateCourse(id, course);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<MessageResponse>> deleteCourse(@PathVariable Long id){
        return courseService.deleteCourse(id)
                .map(response -> {
                    if (response.getMessage().contains("no existe")) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                    }
                    return ResponseEntity.ok(response);
                });
    }

    @GetMapping({"/q"})
    public Flux<CourseDTO> findCourse( @ModelAttribute CourseFilterDto params) {
        System.out.println("params = " + params);
        return courseService.courseFilterByQueryParams(params);

    };

    @PutMapping(path = "/{id}/uploadImage", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<CourseDTO>> uploadImage(@PathVariable Long id, @RequestPart("file") FilePart file) {
        System.out.println("file = " + file);
        return DataBufferUtils.join(file.content())
                .map(buf -> {
                    byte[] bytes = new byte[buf.readableByteCount()];
                    buf.read(bytes);
                    DataBufferUtils.release(buf);
                    return bytes;
                })
                .flatMap(bytes -> Mono.fromCallable(()-> cloudinaryService.upload(bytes,"curso-digital/course", String.valueOf(id))))
                .flatMap(result->{
                    String imageUrl=(String) result.get("secure_url");
                    return courseService.updateCourseImage(id, imageUrl);
                })
                .map(ResponseEntity::ok)
                .onErrorResume(e->
                        Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build()));
    };


}
