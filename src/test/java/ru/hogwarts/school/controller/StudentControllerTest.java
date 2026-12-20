package ru.hogwarts.school.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;                    // было: ...test.web.client
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;                     // не меняем
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import ru.hogwarts.school.dto.FacultyDto;
import ru.hogwarts.school.dto.StudentDto;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.repository.StudentRepository;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
public class StudentControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private FacultyRepository facultyRepository;

    private String url(String path) {
        return "http://localhost:" + port + "/student" + path;
    }

    private Faculty createFaculty(String name, String color) {
        Faculty faculty = new Faculty();
        faculty.setName(name);
        faculty.setColor(color);
        return facultyRepository.save(faculty);
    }

    private Student createStudent(String name, int age, Faculty faculty) {
        Student student = new Student();
        student.setName(name);
        student.setAge(age);
        student.setFaculty(faculty);
        return studentRepository.save(student);
    }

    // 1. GET /student/{id}
    @Test
    void getStudent_shouldReturnStudentDto() {
        Faculty faculty = createFaculty("TestFac", "red");
        Student saved = createStudent("Гарри", 15, faculty);

        ResponseEntity<StudentDto> response =
                restTemplate.getForEntity(url("/" + saved.getId()), StudentDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Гарри");
        assertThat(response.getBody().getAge()).isEqualTo(15);
    }

    // 2. GET /student/{id} — не найден
    @Test
    void getStudent_shouldReturn404_whenStudentDoesNotExist() {
        ResponseEntity<StudentDto> response =
                restTemplate.getForEntity(url("/-1"), StudentDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    // 3. POST /student
    @Test
    void createStudent_shouldSaveAndReturnStudent() {
        Faculty faculty = createFaculty("TestFac2", "blue");
        Student toCreate = new Student();
        toCreate.setName("Гермиона");
        toCreate.setAge(14);
        toCreate.setFaculty(faculty);

        ResponseEntity<StudentDto> response =
                restTemplate.postForEntity(url(""), toCreate, StudentDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("Гермиона");
    }

    // 4. GET /student/{id}/faculty
    @Test
    void getStudentFaculty_shouldReturnFaculty() {
        Faculty faculty = createFaculty("TestFac3", "green");
        Student saved = createStudent("Рон", 14, faculty);

        ResponseEntity<FacultyDto> response =
                restTemplate.getForEntity(url("/" + saved.getId() + "/faculty"), FacultyDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("TestFac3");
    }

    // 5. GET /student/age-between?min=&max=
    @Test
    void getStudentsByAgeBetween_shouldReturnFilteredStudents() {
        Faculty faculty = createFaculty("TestFac4", "yellow");
        createStudent("Юный", 10, faculty);
        createStudent("Средний", 20, faculty);
        createStudent("Старший", 30, faculty);

        ResponseEntity<StudentDto[]> response =
                restTemplate.getForEntity(url("/age-between?min=15&max=25"), StudentDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody())
                .extracting(StudentDto::getAge)
                .allSatisfy(age -> assertThat(age).isBetween(15, 25));
    }

    // 6. GET /student (без параметра — все)
    @Test
    void findStudents_withoutAge_shouldReturnAllStudents() {
        Faculty faculty = createFaculty("TestFac5", "gray");
        createStudent("Иванов", 11, faculty);
        createStudent("Петров", 12, faculty);

        ResponseEntity<StudentDto[]> response =
                restTemplate.getForEntity(url(""), StudentDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThanOrEqualTo(2);
    }

    // 6.1 GET /student?age= — с фильтром
    @Test
    void findStudents_withAge_shouldReturnOnlyMatchingStudents() {
        Faculty faculty = createFaculty("TestFac6", "pink");
        createStudent("Только такой", 17, faculty);
        createStudent("Другой", 19, faculty);

        ResponseEntity<StudentDto[]> response =
                restTemplate.getForEntity(url("?age=17"), StudentDto[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody())
                .extracting(StudentDto::getAge)
                .containsOnly(17);
    }

    // 7. PUT /student
    @Test
    void updateStudent_shouldEditStudent() {
        Faculty faculty = createFaculty("TestFac7", "orange");
        Student saved = createStudent("До правки", 13, faculty);

        saved.setName("После правки");
        saved.setAge(14);

        ResponseEntity<StudentDto> response =
                restTemplate.exchange(url(""), HttpMethod.PUT, new HttpEntity<>(saved), StudentDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getName()).isEqualTo("После правки");
    }

    // 8. DELETE /student/{id}
    @Test
    void deleteStudent_shouldRemoveStudent() {
        Faculty faculty = createFaculty("TestFac8", "white");
        Student saved = createStudent("Удалить меня", 12, faculty);

        ResponseEntity<StudentDto> response =
                restTemplate.exchange(url("/" + saved.getId()), HttpMethod.DELETE, null, StudentDto.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(studentRepository.existsById(saved.getId())).isFalse();
    }

    // 9. POST /student/{id}/avatar — загрузка аватара
    @Test
    void uploadAvatar_shouldSaveAvatar() throws Exception {
        Faculty faculty = createFaculty("TestFac9", "black");
        Student saved = createStudent("С аватаром", 16, faculty);

        // создаём маленький «файл» прямо в тесте — 300 байт, влезает в твой лимит
        byte[] content = new byte[300];
        for (int i = 0; i < content.length; i++) {
            content[i] = (byte) (i % 255);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("avatar", new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return "test.png";
            }
        });

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(url("/" + saved.getId() + "/avatar"), requestEntity, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    // 10. POST /student/{id}/avatar — слишком большой файл
    @Test
    void uploadAvatar_shouldReturn400_whenFileIsTooBig() {
        Faculty faculty = createFaculty("TestFac10", "cyan");
        Student saved = createStudent("С большим файлом", 16, faculty);

        byte[] bigContent = new byte[1024 * 301]; // чуть больше 300 КБ

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("avatar", new ByteArrayResource(bigContent) {
            @Override
            public String getFilename() {
                return "big.png";
            }
        });

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(url("/" + saved.getId() + "/avatar"), requestEntity, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // 11. GET /student/{id}/avatar/preview — скачивание аватара
    @Test
    void downloadAvatar_shouldReturnAvatarBytes() throws Exception {
        Faculty faculty = createFaculty("TestFac11", "magenta");
        Student saved = createStudent("Со вторым аватаром", 16, faculty);

        // сначала загружаем аватар, чтобы было что читать
        byte[] content = "test image content".getBytes();
        HttpHeaders uploadHeaders = new HttpHeaders();
        uploadHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> uploadBody = new LinkedMultiValueMap<>();
        uploadBody.add("avatar", new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return "test.png";
            }
        });
        restTemplate.postForEntity(url("/" + saved.getId() + "/avatar"),
                new HttpEntity<>(uploadBody, uploadHeaders), String.class);

        // теперь читаем превью
        ResponseEntity<byte[]> response =
                restTemplate.getForEntity(url("/" + saved.getId() + "/avatar/preview"), byte[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThan(0);
        // у PNG будет соответствующий MIME-тип
        assertThat(response.getHeaders().getContentType().toString()).contains("image");
    }
}
