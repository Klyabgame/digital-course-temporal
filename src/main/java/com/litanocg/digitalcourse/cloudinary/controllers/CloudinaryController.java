package com.litanocg.digitalcourse.cloudinary.controllers;


import com.litanocg.digitalcourse.cloudinary.services.CloudinaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;


import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/files")
public class CloudinaryController {


    private final CloudinaryService cloudinaryService;

    public CloudinaryController(CloudinaryService cloudinaryService) {
        this.cloudinaryService = cloudinaryService;
    }


    @PostMapping("/upload")
    public Mono<ResponseEntity<Map<String,Object>>> upload(
            @RequestPart("file") byte[] bytes,
            @RequestPart("folder") String folder ,
            @RequestPart("publicId") String publicId) {
        return cloudinaryService.upload(bytes, folder, publicId)
                .map(ResponseEntity::ok);

    }

//    @PostMapping("/upload")
//    public ResponseEntity <Map> upload(@RequestPart("file") byte[] bytes, String folder , String publicId) throws IOException {
//        Map result= cloudinaryService.upload(bytes,folder,publicId);
//        return ResponseEntity.ok().body(result);
//    }
}
