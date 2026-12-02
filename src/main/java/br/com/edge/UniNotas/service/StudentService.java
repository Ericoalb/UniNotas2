package br.com.edge.UniNotas.service;

import br.com.edge.UniNotas.database.model.ClassEntity;
import br.com.edge.UniNotas.database.model.CollegeEntity;
import br.com.edge.UniNotas.database.model.RolesEntity;
import br.com.edge.UniNotas.database.model.StudentEntity;
import br.com.edge.UniNotas.database.model.UserEntity;
import br.com.edge.UniNotas.database.repository.IClassRepository;
import br.com.edge.UniNotas.database.repository.ICollegeRepository;
import br.com.edge.UniNotas.database.repository.IStudentyRepository;
import br.com.edge.UniNotas.database.repository.RefreshTokenRepository;
import br.com.edge.UniNotas.database.repository.RolesRepository;
import br.com.edge.UniNotas.database.repository.UserRepository;
import br.com.edge.UniNotas.dto.StudentDto;
import br.com.edge.UniNotas.exception.BadRequestException;
import br.com.edge.UniNotas.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final IStudentyRepository studentyRepository;
    private final IClassRepository classRepository;
    private final ICollegeRepository collegeRepository;
    private final UserRepository userRepository;
    private final RolesRepository rolesRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void saveStudent(StudentDto studentDto) throws NotFoundException, BadRequestException {
        if (userRepository.findByEmail(studentDto.getEmail()) != null) {
            throw new BadRequestException("Aluno já cadastrado no sistema com este e-mail");
        }

        if (studentyRepository.existsByMatricula(studentDto.getMatricula())) {
            throw new BadRequestException("Já existe um aluno cadastrado com esta matrícula");
        }

        CollegeEntity collegeEntity = collegeRepository.findByName(studentDto.getCollege());
        if (collegeEntity == null) {
            throw new NotFoundException("Faculdade informada não está cadastrada no sistema");
        }

        ClassEntity classEntity = classRepository.findByNameAndCourse(studentDto.getCollege(), studentDto.getCourse());
        if (classEntity == null) {
            throw new NotFoundException("Turma/Curso não cadastrado para esta faculdade");
        }

        RolesEntity alunoRole = rolesRepository.findByName("ALUNO")
                .orElseThrow(() -> new NotFoundException("Perfil ALUNO não cadastrado no sistema"));

        Set<RolesEntity> roles = new HashSet<>();
        roles.add(alunoRole);

        UserEntity userEntity = UserEntity.builder()
                .email(studentDto.getEmail())
                .password(passwordEncoder.encode(studentDto.getPassword()))
                .roles(roles)
                .build();

        StudentEntity studentEntity = StudentEntity.builder()
                .name(studentDto.getName())
                .matricula(studentDto.getMatricula())
                .clas(classEntity)
                .user(userEntity)
                .build();

        studentyRepository.save(studentEntity);
    }

    public List<StudentDto> findAllStudents() {
        return studentyRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public void updateStudent(StudentDto studentDto, Integer id) throws NotFoundException, BadRequestException {
        StudentEntity studentEntity = studentyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Estudante não cadastrado"));

        CollegeEntity collegeEntity = collegeRepository.findByName(studentDto.getCollege());
        if (collegeEntity == null) {
            throw new NotFoundException("Faculdade não cadastrada");
        }

        ClassEntity classEntity = classRepository.findByNameAndCourse(studentDto.getCollege(), studentDto.getCourse());
        if (classEntity == null) {
            throw new NotFoundException("Curso não cadastrado na faculdade");
        }

        UserEntity userEntity = studentEntity.getUser();
        UserEntity existingUserWithEmail = userRepository.findByEmail(studentDto.getEmail());
        if (existingUserWithEmail != null && !existingUserWithEmail.getId().equals(userEntity.getId())) {
            throw new BadRequestException("E-mail já está em uso por outro usuário");
        }

        userEntity.setEmail(studentDto.getEmail());
        if (studentDto.getPassword() != null && !studentDto.getPassword().isBlank()) {
            userEntity.setPassword(passwordEncoder.encode(studentDto.getPassword()));
        }

        studentEntity.setName(studentDto.getName());
        studentEntity.setMatricula(studentDto.getMatricula());
        studentEntity.setClas(classEntity);

        studentyRepository.save(studentEntity);
    }

    @Transactional
    public void deleteStudent(Integer id) throws NotFoundException {
        StudentEntity studentEntity = studentyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Aluno não cadastrado"));

        if (studentEntity.getClas() != null && studentEntity.getClas().getStudentList() != null) {
            studentEntity.getClas().getStudentList().remove(studentEntity);
        }

        if (studentEntity.getUser() != null) {
            refreshTokenRepository.deleteByUser(studentEntity.getUser());
        }

        studentyRepository.delete(studentEntity);
    }

    private StudentDto toDto(StudentEntity studentEntity) {
        ClassEntity clas = studentEntity.getClas();
        String collegeName = null;
        String courseName = null;

        if (clas != null) {
            collegeName = clas.getCollege() != null ? clas.getCollege().getName() : clas.getName();
            courseName = clas.getCourse();
        }

        return StudentDto.builder()
                .id(studentEntity.getId())
                .name(studentEntity.getName())
                .email(studentEntity.getUser() != null ? studentEntity.getUser().getEmail() : null)
                .matricula(studentEntity.getMatricula())
                .college(collegeName)
                .course(courseName)
                .build();
    }
}
