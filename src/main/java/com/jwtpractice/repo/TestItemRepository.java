package com.jwtpractice.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jwtpractice.entity.TestItem;

@Repository
public interface TestItemRepository extends JpaRepository<TestItem, Integer> {
}
