package ru.hogwarts.school.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.service.AvatarService;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Optional;

@RestController
@RequestMapping("avatar")
public class AvatarController {
    private final AvatarService avatarService;

    public AvatarController(AvatarService avatarService) {
        this.avatarService = avatarService;
    }

    // 1. Загрузка картинки: сохраняем на диск и в БД
    @PostMapping(value = "{studentId}/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadAvatar(
            @PathVariable long studentId,
            @RequestParam MultipartFile avatar) {
        try {
            avatarService.uploadAvatar(studentId, avatar);
            return ResponseEntity.ok().body("Аватар загружен");
        } catch (FileNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Ошибка при сохранении файла");
        }
    }

    // 2. Картинка из БД
    @GetMapping(value = "{studentId}/avatar-from-db")
    public ResponseEntity<byte[]> getAvatarFromDb(@PathVariable long studentId) {
        try {
            Avatar avatar = avatarService.findAvatarInDb(studentId);
            return buildImageResponse(avatar);
        } catch (FileNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // 3. Картинка из директории
    @GetMapping(value = "{studentId}/avatar-from-disk")
    public ResponseEntity<byte[]> getAvatarFromDisk(@PathVariable long studentId) {
        try {
            Avatar avatar = avatarService.findAvatarOnDisk(studentId);
            return buildImageResponse(avatar);
        } catch (FileNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // общая сборка ответа: правильный тип содержимого и размер
    private ResponseEntity<byte[]> buildImageResponse(Avatar avatar) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(avatar.getMediaType()));
        headers.setContentLength(avatar.getFileSize());
        return ResponseEntity.ok().headers(headers).body(avatar.getData());
    }
}
