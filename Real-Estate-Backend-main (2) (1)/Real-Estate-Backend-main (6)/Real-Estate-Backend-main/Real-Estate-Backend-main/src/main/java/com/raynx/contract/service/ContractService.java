package com.raynx.contract.service;

import com.raynx.contract.dto.ContractResponseDto;
import com.raynx.contract.dto.SignContractRequest;
import com.raynx.contract.entity.Contract;

public interface ContractService {

    ContractResponseDto getContract(Long transactionId);



    ContractResponseDto signContract(SignContractRequest request, String userEmail);

    byte[] downloadContractPdf(Long transactionId);
}