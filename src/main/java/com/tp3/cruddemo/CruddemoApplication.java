package com.tp3.cruddemo;

import com.tp3.cruddemo.dao.StudentDAO;
import com.tp3.cruddemo.entity.Student;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class CruddemoApplication {
	public static void main(String[] args) {
		SpringApplication.run(CruddemoApplication.class, args);
	}
	@Bean
	public CommandLineRunner commandLineRunner(StudentDAO studentDAO) {
		return runner -> {
			List<Student> theStudents = studentDAO.findByLastName("Ali");
			theStudents.forEach(System.out::println);
//			List<Student> theStudents = studentDAO.findAll();
//			for (Student s : theStudents) {
//				System.out.println(s);
//			}
			//Student myStudent = studentDAO.findById(1);
			//System.out.println("Found the student: " + myStudent);
			//createStudent(studentDAO);
		};
	}
	private void createStudent(StudentDAO studentDAO) {
		Student tempStudent = new Student("Ahmed", "Ali", "Ahmed@test.com");
		studentDAO.save(tempStudent);
		System.out.println("Saved student. Generated id: " + tempStudent.getId());
	}
}
