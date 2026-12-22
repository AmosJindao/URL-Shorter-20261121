package com.urlshortener.repository;

import com.urlshortener.entity.IdempotencyKey;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, IdempotencyKey.Id> {
}
