package com.managertask.student_management.service.imp;

import com.managertask.student_management.dto.StudentDto;
import com.managertask.student_management.model.Students;
import com.managertask.student_management.repository.StudentRepository;
import com.managertask.student_management.service.StudentService;
import jakarta.persistence.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;
    private final ModelMapper mapper;

    public StudentServiceImpl(StudentRepository studentRepository, ModelMapper mapper) {
        this.studentRepository = studentRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDto> getStudents(int page, int size) {
        log.info("Fetching students - page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return studentRepository.findByActiveTrue(pageable)
                .map(student -> mapper.map(student, StudentDto.class));
    }

    @Override
    public StudentDto createStudent(StudentDto studentDto) {
        log.info("Creating student with email: {}", studentDto.getEmail());
        Students student = mapper.map(studentDto, Students.class);
        Students savedStudent = studentRepository.save(student);
        log.info("Student created with id: {}", savedStudent.getId());
        return mapper.map(savedStudent, StudentDto.class);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDto getStudentById(Long id) {
        log.info("Fetching student with id: {}", id);
        Students student = studentRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));
        return mapper.map(student, StudentDto.class);
    }

    @Override
    public StudentDto updateStudent(Long id, StudentDto studentDto) {
        log.info("Updating student with id: {}", id);
        Students existingStudent = studentRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));

        studentDto.setId(id);
        mapper.map(studentDto, existingStudent);

        Students updatedStudent = studentRepository.save(existingStudent);
        log.info("Student updated with id: {}", updatedStudent.getId());
        return mapper.map(updatedStudent, StudentDto.class);
    }

    @Override
    public void deleteStudent(Long id) {
        log.info("Deleting student with id: {}", id);
        Students student = studentRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + id));
        student.setActive(false);
        studentRepository.save(student);
        log.info("Student deactivated with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return studentRepository.existsByEmailIgnoreCase(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByPhoneNumber(String phoneNumber) {
        return studentRepository.existsByPhoneNumber(phoneNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmailAndIdNot(String email, Long id) {
        return studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id) {
        return studentRepository.existsByPhoneNumberAndIdNot(phoneNumber, id);
    }
    @Override
    public List<Students> getAllStudents() {
        return studentRepository.findByActiveTrue().stream()
                .map(student->mapper.map(student, Students.class))
                .collect(Collectors.toList());
    }
}