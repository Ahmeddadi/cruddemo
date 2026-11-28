package com.tp3.cruddemo.dao;

import com.tp3.cruddemo.entity.Student;

import java.util.List;

public interface StudentDAO {

    void save(Student theStudent);

    Student findById(Integer id);

    List<Student> findAll();

    List<Student> findAllOrderByLastName(boolean descending);

    List<Student> findByLastName(String theLastName);

    void update(Student theStudent);

    void delete(Integer id);

    int deleteAll();

    // Bonus 5.7 : bulk update
    int updateEmailByLastName(String newEmail, String lastName);
}
