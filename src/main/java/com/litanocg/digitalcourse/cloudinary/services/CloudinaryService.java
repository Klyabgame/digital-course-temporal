package com.litanocg.digitalcourse.cloudinary.services;



import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.retry.Retry;


import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Map;

@Service
@Validated
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public Mono<Map<String,Object>> upload(
            @NotNull byte[] bytes,
            @NotBlank String folder ,
            @NotBlank String publicId){

        Map<String,Object> opts= ObjectUtils.asMap(
                "folder", folder.trim(),
                "public_id", publicId.trim(),
                "overwrite", true,
                "unique_filename",false,
                "resource_type","image",
                "secure",true
        );

        return  Mono.fromCallable(()->cloudinary.uploader().upload(bytes,opts))
                .map(res-> (Map<String,Object>) res)
                .subscribeOn(Schedulers.boundedElastic())
                .timeout(Duration.ofSeconds(20))
                .retryWhen(Retry.backoff(2,Duration.ofMillis(300))
                        .filter(t-> t instanceof IOException || t instanceof UncheckedIOException));
    }


//    public Map upload(
//            @NotNull byte[] bytes,
//            @NotBlank String folder ,
//            @NotBlank String publicId)throws IOException {
//        return cloudinary.uploader().upload(bytes, ObjectUtils.asMap(
//                "folder",folder,
//                "public_id",publicId,
//                "overwrite",true,
//                "resource_type","image"
//        ));
//    }

}
