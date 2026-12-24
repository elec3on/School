package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;                    // было: ...test.web.client
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;                     // не меняем
import org.springframework.http.*;
import ru.hogwarts.school.dto.FacultyDto;
import ru.hogwarts.school.dto.StudentDto;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class FacultyControllerIT {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private FacultyRepository facultyRepository;

    @Autowired
    private StudentRepository studentRepository;

    private String url(String path) {
        return "http://localhost:" + port + "/faculty" + path;
    }

    private Faculty createFaculty(String name, String color) {
        Faculty faculty = new Faculty();
        faculty.setName(name);
        faculty.setColor(color);
        return facultyRepository.save(faculty);
    }

    // 1. GET /faculty/{id}
    @Test
    void getFaculty_shouldReturnFacultyDto() {
        Faculty saved = createFaculty("Слизерин", "green");

        ResponseEntity<FacultyDto> response =
                restTemplate.getForEntity(url("/" + saved.getId()), FacultyDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Слизерин");
        assertThat(response.getBody().getColor()).isEqualTo("green");
    }

    // 2. GET /faculty/{id} — не найден
    @Test
    void getFaculty_shouldReturn404_whenFacultyDoesNotExist() {
        ResponseEntity<FacultyDto> response =
                restTemplate.getForEntity(url("/-1"), FacultyDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // 3. POST /faculty
    @Test
    void createFaculty_shouldSaveAndReturnFaculty() {
        Faculty toCreate = new Faculty();
        toCreate.setName("Гриффиндор");
        toCreate.setColor("red");

        ResponseEntity<FacultyDto> response =
                restTemplate.postForEntity(url(""), toCreate, FacultyDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Гриффиндор");
    }

    // 4. GET /faculty (все факультеты)
    @Test
    void getAllFaculties_shouldReturnListOfFaculties() {
        createFaculty("ТестФакА", "red");
        createFaculty("ТестФакБ", "blue");

        ResponseEntity<FacultyDto[]> response =
                restTemplate.getForEntity(url(""), FacultyDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThanOrEqualTo(2);
    }

    // 5. GET /faculty?search= — поиск по имени или цвету
    @Test
    void findByNameOrColor_shouldSearchByNameIgnoreCase() {
        createFaculty("Гриффиндор", "red");
        createFaculty("Пуффендуй", "yellow");

        ResponseEntity<FacultyDto[]> response =
                restTemplate.getForEntity(url("/search/{s}"), FacultyDto[].class, "гриффиндор");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody())
                .extracting(FacultyDto::getName)
                .contains("Гриффиндор");
    }

    // 5.1 Поиск по цвету
    @Test
    void findByNameOrColor_shouldSearchByColor() {
        createFaculty("КрасныйФак", "red");
        createFaculty("СинийФак", "blue");

        ResponseEntity<FacultyDto[]> response =
                restTemplate.getForEntity(url("/search={s}"), FacultyDto[].class, "red");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody())
                .extracting(FacultyDto::getColor)
                .contains("red");
    }

    // 6. PUT /faculty
    @Test
    void editFaculty_shouldUpdateFaculty() {
        Faculty saved = createFaculty("До правки", "red");
        saved.setName("После правки");
        saved.setColor("blue");

        ResponseEntity<FacultyDto> response =
                restTemplate.exchange(url(""), HttpMethod.PUT, new HttpEntity<>(saved), FacultyDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("После правки");
    }

    // 7. DELETE /faculty/{id}
    @Test
    void deleteFaculty_shouldRemoveFaculty() {
        Faculty saved = createFaculty("Удалить факультет", "green");

        ResponseEntity<FacultyDto> response =
                restTemplate.exchange(url("/" + saved.getId()), HttpMethod.DELETE, null, FacultyDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(facultyRepository.existsById(saved.getId())).isFalse();
    }

    // 8. GET /faculty/{id}/students — студенты факультета
    @Test
    void getStudentsByFaculty_shouldReturnStudentsOfFaculty() {
        Faculty faculty = createFaculty("Факультет с учениками", "green");
        Student s1 = new Student();
        s1.setName("Ученик 1");
        s1.setAge(11);
        s1.setFaculty(faculty);
        studentRepository.save(s1);

        Student s2 = new Student();
        s2.setName("Ученик 2");
        s2.setAge(12);
        s2.setFaculty(faculty);
        studentRepository.save(s2);

        ResponseEntity<StudentDto[]> response =
                restTemplate.getForEntity(url("/" + faculty.getId() + "/students"), StudentDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody())
                .extracting(StudentDto::getName)
                .contains("Ученик 1", "Ученик 2");
    }
}
