package ru.hogwarts.school.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.dto.FacultyDto;
import ru.hogwarts.school.dto.StudentDto;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.service.StudentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = StudentController.class)
public class StudentControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    private final long TEST_ID = 1L;

    // 1. GET /student/{id} — студент найден
    @Test
    void getStudent_shouldReturnStudent() throws Exception {
        StudentDto dto = new StudentDto(TEST_ID, "Гарри", 15, null);
        when(studentService.findStudentDto(TEST_ID)).thenReturn(dto);

        mockMvc.perform(get("/student/" + TEST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID))
                .andExpect(jsonPath("$.name").value("Гарри"))
                .andExpect(jsonPath("$.age").value(15));
    }

    // 1.1. GET /student/{id} — студент не найден
    @Test
    void getStudent_shouldReturn404_whenNotFound() throws Exception {
        when(studentService.findStudentDto(TEST_ID)).thenReturn(null);

        mockMvc.perform(get("/student/" + TEST_ID))
                .andExpect(status().isNotFound());
    }

    // 2. POST /student
    @Test
    void createStudent_shouldCreateStudent() throws Exception {
        StudentDto created = new StudentDto(TEST_ID, "Гермиона", 14, null);
        when(studentService.addStudent(any(Student.class))).thenReturn(created);

        mockMvc.perform(post("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID))
                .andExpect(jsonPath("$.name").value("Гермиона"));
    }

    // 3. GET /student/{id}/faculty
    @Test
    void getStudentFaculty_shouldReturnFaculty() throws Exception {
        FacultyDto facultyDto = new FacultyDto(TEST_ID, "Гриффиндор", "red", List.of());
        StudentDto dto = new StudentDto(TEST_ID, "Рон", 14, facultyDto);
        when(studentService.findStudentDto(TEST_ID)).thenReturn(dto);

        mockMvc.perform(get("/student/" + TEST_ID + "/faculty"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Гриффиндор"))
                .andExpect(jsonPath("$.color").value("red"));
    }

    // 4. GET /student/age-between
    @Test
    void getStudentsByAgeBetween_shouldReturnFilteredStudents() throws Exception {
        List<StudentDto> students = List.of(
                new StudentDto(1L, "Юный", 16, null),
                new StudentDto(2L, "Средний", 20, null)
        );
        when(studentService.findByAgeBetween(15, 25)).thenReturn(students);

        mockMvc.perform(get("/student/age-between").param("min", "15").param("max", "25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Юный"))
                .andExpect(jsonPath("$[1].age").value(20));
    }

    // 5. GET /student — с фильтром по возрасту и без него
    @Test
    void findStudents_shouldHandleAgeParameter() throws Exception {
        List<StudentDto> all = List.of(
                new StudentDto(1L, "Иванов", 11, null),
                new StudentDto(2L, "Петров", 17, null)
        );
        when(studentService.findStudents()).thenReturn(all);
        when(studentService.findByAge(17)).thenReturn(
                List.of(new StudentDto(2L, "Петров", 17, null)));

        // без параметра — все студенты
        mockMvc.perform(get("/student"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        // с параметром — только совпавшие по возрасту
        mockMvc.perform(get("/student").param("age", "17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Петров"));
    }

    // 6. PUT /student
    @Test
    void updateStudent_shouldEditStudent() throws Exception {
        StudentDto updated = new StudentDto(TEST_ID, "После правки", 14, null);
        when(studentService.editStudent(any(Student.class))).thenReturn(updated);

        mockMvc.perform(put("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("После правки"));
    }

    // 6.1. PUT /student — не найден
    @Test
    void updateStudent_shouldReturn404_whenNotFound() throws Exception {
        StudentDto notFound = new StudentDto(TEST_ID, "Такого нет", 14, null);
        when(studentService.editStudent(any(Student.class))).thenReturn(null);

        mockMvc.perform(put("/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(notFound)))
                .andExpect(status().isNotFound());
    }

    // 7. DELETE /student/{id}
    @Test
    void deleteStudent_shouldDeleteStudent() throws Exception {
        StudentDto deleted = new StudentDto(TEST_ID, "Удалить меня", 12, null);
        when(studentService.deleteStudent(TEST_ID)).thenReturn(deleted);

        mockMvc.perform(delete("/student/" + TEST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID));
    }

    // 8. POST /student/{id}/avatar — загрузка аватара
    @Test
    void uploadAvatar_shouldSaveAvatar() throws Exception {
        byte[] content = new byte[300]; // в пределах лимита 300 КБ
        MockMultipartFile file = new MockMultipartFile(
                "avatar", "test.png", MediaType.IMAGE_PNG_VALUE, content);

        mockMvc.perform(multipart("/student/" + TEST_ID + "/avatar").file(file))
                .andExpect(status().isOk());
    }

    // 8.1. POST /student/{id}/avatar — файл слишком большой
    @Test
    void uploadAvatar_shouldReturn400_whenFileTooBig() throws Exception {
        byte[] big = new byte[1024 * 301];
        MockMultipartFile file = new MockMultipartFile(
                "avatar", "big.png", MediaType.IMAGE_PNG_VALUE, big);

        mockMvc.perform(multipart("/student/" + TEST_ID + "/avatar").file(file))
                .andExpect(status().isBadRequest());
    }

    // 9. GET /student/{id}/avatar/preview
    @Test
    void downloadAvatar_shouldReturnAvatarBytes() throws Exception {
        Avatar avatar = new Avatar();
        avatar.setData("test image".getBytes());
        avatar.setMediaType(MediaType.IMAGE_PNG_VALUE);
        when(studentService.findAvatar(TEST_ID)).thenReturn(avatar);

        mockMvc.perform(get("/student/" + TEST_ID + "/avatar/preview"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG_VALUE))
                .andExpect(content().bytes("test image".getBytes()));
    }
}