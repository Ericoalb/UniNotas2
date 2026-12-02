package br.com.edge.UniNotas.controller;

import br.com.edge.UniNotas.dto.StudentDto;
import br.com.edge.UniNotas.exception.BadRequestException;
import br.com.edge.UniNotas.exception.NotFoundException;
import br.com.edge.UniNotas.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/students")
@RequiredArgsConstructor
@Validated
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyAuthority('ALUNO', 'ADMIN')")
    public List<StudentDto> findAllStudents() {
        return studentService.findAllStudents();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ALUNO', 'ADMIN')")
    public void saveStudent(@Valid @RequestBody StudentDto studentDto) throws NotFoundException, BadRequestException {
        studentService.saveStudent(studentDto);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyAuthority('ALUNO', 'ADMIN')")
    public void updateStudent(@PathVariable Integer id, @Valid @RequestBody StudentDto studentDto) throws NotFoundException, BadRequestException {
        studentService.updateStudent(studentDto, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ADMIN')")
    public void deleteStudent(@PathVariable Integer id) throws NotFoundException {
        studentService.deleteStudent(id);
    }
}
