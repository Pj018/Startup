package com.repository;

import com.model.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findByType(String type);
    List<Resource> findByActiveTrue();
    List<Resource> findByTypeAndActiveTrue(String type);
    List<Resource> findByLocationContainingIgnoreCase(String location);
}
