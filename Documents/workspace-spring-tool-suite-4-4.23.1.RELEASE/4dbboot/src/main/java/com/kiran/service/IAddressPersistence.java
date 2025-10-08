package com.kiran.service;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kiran.entities.address;

public interface IAddressPersistence extends JpaRepository<address, Long> {
}
