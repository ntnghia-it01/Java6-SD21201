package com.fpoly.java6.jpas;

import org.springframework.data.jpa.repository.JpaRepository;
import com.fpoly.java6.entities.AddressEntity;

public interface AddressJPA extends JpaRepository<AddressEntity, Integer> {
}
