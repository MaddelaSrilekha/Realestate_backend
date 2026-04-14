package com.raynx.contract.service.serviceimpl;

import com.raynx.contract.dto.ContractResponseDto;
import com.raynx.contract.dto.SignContractRequest;
import com.raynx.contract.entity.Contract;
import com.raynx.contract.repository.ContractRepository;
import com.raynx.contract.service.ContractService;
import com.raynx.contract.service.PdfContractService;
import com.raynx.transaction.entity.Transaction;
import com.raynx.common.exception.ResourceNotFoundException;

import com.raynx.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {

    private final ContractRepository contractRepository;
    private final TransactionRepository transactionRepository;
    private final PdfContractService pdfContractService;

    // ====================================================
    //  GET CONTRACT (FIRST STEP)
    // ====================================================
    @Override
    public ContractResponseDto getContract(Long transactionId) {

        Contract contract = contractRepository.findByTransaction_Id(transactionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Contract not found"));

        return mapToDto(contract);
    }

    // ====================================================
    //SIGN CONTRACT (SECOND STEP)
    // ====================================================
    @Override
    public ContractResponseDto signContract(SignContractRequest request, String userEmail) {

        Contract contract = contractRepository
                .findByTransaction_Id(request.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        Transaction transaction = contract.getTransaction();

        String buyerEmail = transaction.getBuyer().getEmail();
        String sellerEmail = transaction.getProperty().getOwner().getEmail();

        //  Block if fully signed
        if (Boolean.TRUE.equals(contract.getBuyerSigned()) &&
                Boolean.TRUE.equals(contract.getSellerSigned())) {
            throw new RuntimeException("Contract already fully signed");
        }

        // Prevent double signing
        if ("BUYER".equalsIgnoreCase(request.getSignedBy())
                && Boolean.TRUE.equals(contract.getBuyerSigned())) {
            throw new RuntimeException("Buyer already signed");
        }

        if ("SELLER".equalsIgnoreCase(request.getSignedBy())
                && Boolean.TRUE.equals(contract.getSellerSigned())) {
            throw new RuntimeException("Seller already signed");
        }

        // Validate BUYER
        if ("BUYER".equalsIgnoreCase(request.getSignedBy())) {

            if (!buyerEmail.equalsIgnoreCase(userEmail)) {
                throw new RuntimeException("Only buyer can sign as BUYER");
            }

            contract.setBuyerSigned(true);
        }

        //  Validate SELLER
        if ("SELLER".equalsIgnoreCase(request.getSignedBy())) {

            if (!sellerEmail.equalsIgnoreCase(userEmail)) {
                throw new RuntimeException("Only seller can sign as SELLER");
            }

            contract.setSellerSigned(true);
        }

        Contract saved = contractRepository.save(contract);

        return mapToDto(saved);
    }

    // ====================================================
    //  DOWNLOAD CONTRACT PDF (FINAL STEP)
    // ====================================================
    @Override
    public byte[] downloadContractPdf(Long transactionId) {

        Contract contract = contractRepository.findByTransaction_Id(transactionId)
                .orElseThrow(() -> new RuntimeException("Contract not found"));

        //  Optional: allow download only if fully signed
        if (!Boolean.TRUE.equals(contract.getBuyerSigned()) ||
                !Boolean.TRUE.equals(contract.getSellerSigned())) {
            throw new RuntimeException("Contract not fully signed");
        }

        Transaction transaction = contract.getTransaction();

        return pdfContractService.generateContractPdf(transaction,contract);
    }

    // ====================================================
    //  ENTITY -- DTO MAPPING
    // ====================================================
    private ContractResponseDto mapToDto(Contract contract) {

        Transaction t = contract.getTransaction();

        String status;

        if (Boolean.TRUE.equals(contract.getBuyerSigned()) &&
                Boolean.TRUE.equals(contract.getSellerSigned())) {
            status = "FULLY_SIGNED";
        } else if (Boolean.TRUE.equals(contract.getBuyerSigned()) ||
                Boolean.TRUE.equals(contract.getSellerSigned())) {
            status = "PARTIALLY_SIGNED";
        } else {
            status = "DRAFT";
        }

        return ContractResponseDto.builder()
                .contractId(contract.getId())
                .transactionId(t.getId())
                .buyerEmail(t.getBuyer().getEmail())
                .sellerEmail(t.getProperty().getOwner().getEmail())
                .buyerSigned(contract.getBuyerSigned())
                .sellerSigned(contract.getSellerSigned())
                .status(status)
                .build();
    }
}