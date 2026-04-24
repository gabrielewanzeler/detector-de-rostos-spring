package com.gabriele.object_detection_api.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.gabriele.object_detection_api.dto.ImageResponse;
import com.gabriele.object_detection_api.service.FaceDetectionService;

@RestController
@RequestMapping("/image")
@CrossOrigin(origins = "*")
public class ImageController {

    private final FaceDetectionService faceService;

    public ImageController(FaceDetectionService faceService) {
        this.faceService = faceService;
    }

    @PostMapping("/upload")
    public ResponseEntity<ImageResponse> uploadImage(@RequestParam("file") MultipartFile arquivo) {
        try {
            ImageResponse response = faceService.analisarImagem(arquivo);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/upload-with-face")
    public ResponseEntity<byte[]> uploadComRosto(@RequestParam("file") MultipartFile arquivo) {
        try {
            byte[] imagemComRostos = faceService.detectarEDesenharRostos(arquivo.getBytes());

            return ResponseEntity
                    .ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(imagemComRostos);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/blur-faces")
    public ResponseEntity<byte[]> borrarRostos(@RequestParam("file") MultipartFile arquivo) {
        try {
            byte[] imagemComBorrao = faceService.borrarRostos(arquivo.getBytes());

            return ResponseEntity
                    .ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(imagemComBorrao);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}