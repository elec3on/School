package ru.hogwarts.school.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;
import ru.hogwarts.school.repository.StudentRepository;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AvatarService {
    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    // директория, куда складываем файлы на диске
    @Value("${avatars.dir}")
    private String avatarsDir;

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
    }

    // Загрузка: сохранить на диск и в БД
    public void uploadAvatar(long studentId, MultipartFile file) throws IOException {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new FileNotFoundException("Студент с id=" + studentId + " не найден"));

        String extension = getExtension(file.getOriginalFilename());
        Path filePath = Path.of(avatarsDir, studentId + "." + extension);

        // сохраняем на диск
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, file.getBytes());

        // сохраняем в БД
        Avatar avatar = avatarRepository.findByStudentId(studentId).orElse(new Avatar());
        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(file.getBytes());
        avatarRepository.save(avatar);
    }

    // Чтение из БД
    @Transactional(readOnly = true)
    public Avatar findAvatarInDb(long studentId) throws FileNotFoundException {
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> new FileNotFoundException(
                        "Аватар студента id=" + studentId + " не найден в БД"));
    }

    // Чтение с диска
    @Transactional
    public Avatar findAvatarOnDisk(long studentId) throws IOException {
        return avatarRepository.findByStudentId(studentId)
                .map(a -> {
                    try {
                        a.setData(readFromDisk(a.getFilePath()));
                        return a;
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                })
                .orElseThrow(() -> new FileNotFoundException("Аватар студента id=" + studentId + " не найден на диске"));
    }

    private byte[] readFromDisk(String filePath) throws IOException {
        return Files.readAllBytes(Path.of(filePath));
    }

    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "png";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1);
    }
}
