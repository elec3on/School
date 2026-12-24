package ru.hogwarts.school.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.dto.FacultyDto;
import ru.hogwarts.school.dto.StudentDto;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;
import ru.hogwarts.school.repository.StudentRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static java.nio.file.StandardOpenOption.CREATE_NEW;

@Service
public class StudentService {

    @Value("${avatars.dir.path}")
    private String avatarsDir;

    private final StudentRepository studentRepository;
    private final AvatarRepository avatarRepository;

    @Autowired
    public StudentService(StudentRepository studentRepository, AvatarRepository avatarRepository) {
        this.studentRepository = studentRepository;
        this.avatarRepository = avatarRepository;
    }

    public StudentDto addStudent(Student student) {
        student.setId(null);
        Student saved = studentRepository.save(student);
        return toDto(saved);
    }

    public StudentDto findStudentDto(long id) {
        return toDto(studentRepository.findById(id).orElse(null));
    }

    public List<StudentDto> findStudents() {
        return studentRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public StudentDto editStudent(Student student) {
        if (studentRepository.existsById(student.getId())) {
            return toDto(studentRepository.save(student));
        }
        return null;
    }

    public StudentDto deleteStudent(long id) {
        Student student = studentRepository.findById(id).orElse(null);
        if (student != null) {
            studentRepository.deleteById(id);
        }
        return toDto(student);
    }

    @Transactional(readOnly = true)
    public List<StudentDto> findByAge(int age) {
        return studentRepository.findByAge(age).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentDto> findByAgeBetween(int min, int max) {
        return studentRepository.findByAgeBetween(min, max).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Avatar findAvatar(long studentId) {
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(()-> new IllegalArgumentException("Аватар студента не найден: " + studentId));
    }

    @Transactional
    public void uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден: " + studentId));

        Path filePath = Path.of(avatarsDir, studentId + "." + getExtension(file.getOriginalFilename()));
        // Создаем директорию, если нет
        Files.createDirectories(filePath.getParent());
        Files.deleteIfExists(filePath);

        try (InputStream is = file.getInputStream();
             OutputStream os = Files.newOutputStream(filePath, CREATE_NEW);
             BufferedInputStream bis = new BufferedInputStream(is, 1024);
             BufferedOutputStream bos = new BufferedOutputStream(os, 1024);
        ) {
            bis.transferTo(bos);
        }

        Avatar avatar = avatarRepository.findByStudentId(studentId).orElseGet(Avatar::new);
        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(file.getBytes());

        avatarRepository.save(avatar);
    }

    private String getExtension(String fileName) {
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    public StudentDto toDto(Student student) {
        if (student == null) {
            return null;
        }

        FacultyDto facultyDto = null;
        Faculty faculty = student.getFaculty();
        if (faculty != null) {
            facultyDto = new FacultyDto(
                    faculty.getId(),
                    faculty.getName(),
                    faculty.getColor(),
                    null
            );
        }

        return new StudentDto(student.getId(), student.getName(), student.getAge(), facultyDto);
    }

    public Integer getAllStudentsCount() {
        return studentRepository.getAllStudentsCount();
    }

    public Double getAverageAge() {
        return studentRepository.getAverageAge();
    }

    public List<StudentDto> getLastFiveStudents() {
        return studentRepository.getLastFiveStudents().stream()
                .map(this::toDto)   // твой существующий маппер Student -> StudentDto
                .toList();
    }
}