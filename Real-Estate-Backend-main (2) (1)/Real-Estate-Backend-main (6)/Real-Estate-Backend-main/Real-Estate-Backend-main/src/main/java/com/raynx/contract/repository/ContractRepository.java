package com.raynx.contract.repository;

import com.raynx.contract.entity.Contract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    Optional<Contract> findByTransaction_Id(Long transactionId);

}