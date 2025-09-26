package com.litanocg.digitalcourse.entities.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseFilterDto {
    private String courseName;
    private String coursePrice;
    private String courseDiscount;

}