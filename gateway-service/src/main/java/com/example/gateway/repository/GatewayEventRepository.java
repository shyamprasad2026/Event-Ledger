package com.example.gateway.repository;

import com.example.gateway.entity.GatewayEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GatewayEventRepository extends JpaRepository<GatewayEventEntity, String> {
    List<GatewayEventEntity> findByAccountIdOrderByEventTimestampAsc(String accountId);
}
