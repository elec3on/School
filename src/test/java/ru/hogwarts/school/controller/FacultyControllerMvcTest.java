package ru.hogwarts.school.controller;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.hogwarts.school.dto.FacultyDto;
import ru.hogwarts.school.dto.StudentDto;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.service.FacultyService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = FacultyController.class)
public class FacultyControllerMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FacultyService facultyService;

    private final long TEST_ID = 1L;

    private FacultyDto facultyDto(String name, String color) {
        return new FacultyDto(TEST_ID, name, color, List.of());
    }

    // 1. GET /faculty/{id}
    @Test
    void getFaculty_shouldReturnFaculty() throws Exception {
        when(facultyService.findFaculty(TEST_ID)).thenReturn(facultyDto("Слизерин", "green"));

        mockMvc.perform(get("/faculty/" + TEST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Слизерин"))
                .andExpect(jsonPath("$.color").value("green"));
    }

    // 2. POST /faculty
    @Test
    void createFaculty_shouldCreateFaculty() throws Exception {
        FacultyDto created = facultyDto("Гриффиндор", "red");
        when(facultyService.createFaculty(any(Faculty.class))).thenReturn(created);

        mockMvc.perform(post("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID))
                .andExpect(jsonPath("$.name").value("Гриффиндор"));
    }

    // 3. GET /faculty — все факультеты
    @Test
    void getAllFaculties_shouldReturnAllFaculties() throws Exception {
        when(facultyService.getAllFaculties()).thenReturn(List.of(
                facultyDto("Гриффиндор", "red"),
                facultyDto("Пуффендуй", "yellow")
        ));

        mockMvc.perform(get("/faculty"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Гриффиндор"))
                .andExpect(jsonPath("$[1].color").value("yellow"));
    }

    // 4. GET /faculty?search= — поиск по имени и цвету
    @Test
    void findByNameOrColor_shouldReturnMatchingFaculties() throws Exception {
        when(facultyService.findByNameOrColor("red")).thenReturn(List.of(
                facultyDto("КрасныйФак", "red")
        ));

        mockMvc.perform(get("/faculty").param("search", "red"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].color").value("red"));
    }

    // 5. PUT /faculty
    @Test
    void editFaculty_shouldUpdateFaculty() throws Exception {
        FacultyDto updated = facultyDto("После правки", "blue");
        when(facultyService.editFaculty(any(Faculty.class))).thenReturn(updated);

        mockMvc.perform(put("/faculty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("После правки"));
    }

    // 6. DELETE /faculty/{id}
    @Test
    void deleteFaculty_shouldDeleteFaculty() throws Exception {
        when(facultyService.deleteFaculty(TEST_ID)).thenReturn(facultyDto("Удалить", "green"));

        mockMvc.perform(delete("/faculty/" + TEST_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(TEST_ID));
    }

    // 7. GET /faculty/{id}/students
    @Test
    void getStudentsByFaculty_shouldReturnStudents() throws Exception {
        when(facultyService.getStudentsByFaculty(TEST_ID)).thenReturn(List.of(
                new StudentDto(1L, "Ученик 1", 11, null),
                new StudentDto(2L, "Ученик 2", 12, null)
        ));

        mockMvc.perform(get("/faculty/" + TEST_ID + "/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ученик 1"))
                .andExpect(jsonPath("$[1].name").value("Ученик 2"));
    }

    // 8. GET /faculty/{id} — не найден
    @Test
    void getFaculty_shouldReturn404_whenNotFound() throws Exception {
        when(facultyService.findFaculty(TEST_ID)).thenReturn(null);

        mockMvc.perform(get("/faculty/" + TEST_ID))
                .andExpect(status().isNotFound());
    }
}
