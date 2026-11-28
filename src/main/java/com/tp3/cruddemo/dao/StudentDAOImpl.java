package com.tp3.cruddemo.dao;

import com.tp3.cruddemo.entity.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class StudentDAOImpl implements StudentDAO {

    private final EntityManager entityManager;

    @Autowired
    public StudentDAOImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // CREATE : écriture -> @Transactional
    @Override
    @Transactional
    public void save(Student theStudent) {
        entityManager.persist(theStudent);
    }

    // READ par clé primaire : lecture pure -> pas de @Transactional
    @Override
    public Student findById(Integer id) {
        return entityManager.find(Student.class, id);
    }

    // READ JPQL : on interroge la classe Student, pas la table student
    @Override
    public List<Student> findAll() {
        TypedQuery<Student> theQuery =
                entityManager.createQuery("FROM Student", Student.class);
        return theQuery.getResultList();
    }

    @Override
    public List<Student> findAllOrderByLastName(boolean descending) {
        String jpql = descending
                ? "FROM Student ORDER BY lastName DESC"
                : "FROM Student ORDER BY lastName";
        return entityManager.createQuery(jpql, Student.class).getResultList();
    }

    // READ avec paramètre nommé :theData (protège contre l'injection SQL)
    @Override
    public List<Student> findByLastName(String theLastName) {
        TypedQuery<Student> theQuery = entityManager.createQuery(
                "FROM Student WHERE lastName = :theData", Student.class);
        theQuery.setParameter("theData", theLastName);
        return theQuery.getResultList();
    }

    // UPDATE : merge renvoie l'instance gérée ; l'objet passé reste détaché
    @Override
    @Transactional
    public void update(Student theStudent) {
        entityManager.merge(theStudent);
    }

    // DELETE : remove n'accepte qu'une entité gérée -> find puis remove
    @Override
    @Transactional
    public void delete(Integer id) {
        Student theStudent = entityManager.find(Student.class, id); // 1. lire
        if (theStudent == null) {
            System.out.println("Aucun étudiant avec l'id " + id + " : rien à supprimer.");
            return;
        }
        entityManager.remove(theStudent); // 2. supprimer
    }

    // DELETE en masse : une seule requête, renvoie le nombre de lignes affectées
    @Override
    @Transactional
    public int deleteAll() {
        return entityManager.createQuery("DELETE FROM Student").executeUpdate();
    }

    // UPDATE en masse
    @Override
    @Transactional
    public int updateEmailByLastName(String newEmail, String lastName) {
        return entityManager.createQuery(
                        "UPDATE Student SET email = :em WHERE lastName = :ln")
                .setParameter("em", newEmail)
                .setParameter("ln", lastName)
                .executeUpdate();
    }
}
