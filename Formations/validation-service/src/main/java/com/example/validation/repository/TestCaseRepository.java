package com.example.validation.repository;


import com.example.validation.model.TestCase;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;



public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
     List<TestCase> findByDefiId(Long defiId);
}
