package com.raynx.transaction.repository;

import com.raynx.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // =========================
    // 🏠 SELLER (RESALE FLOW)
    // =========================

    @Query("""
        SELECT COALESCE(SUM(t.totalAmount), 0)
        FROM Transaction t
        WHERE t.property IS NOT NULL
        AND t.property.owner.email = :sellerEmail
    """)
    double getSellerRevenue(@Param("sellerEmail") String sellerEmail);

    @Query("""
        SELECT COUNT(t)
        FROM Transaction t
        WHERE t.property IS NOT NULL
        AND t.property.owner.email = :sellerEmail
    """)
    long countTransactionsBySeller(@Param("sellerEmail") String sellerEmail);

    long countByProperty_Owner_Email(String ownerEmail);


    // =========================
    // 🏢 BUILDER (PROJECT FLOW)
    // =========================

    @Query("""
        SELECT COALESCE(SUM(t.totalAmount), 0)
        FROM Transaction t
        WHERE t.project IS NOT NULL
        AND t.project.builder.email = :email
    """)
    double getBuilderRevenue(@Param("email") String email);

    @Query("""
        SELECT COUNT(t)
        FROM Transaction t
        WHERE t.project IS NOT NULL
        AND t.project.builder.email = :email
    """)
    long countBuilderTransactions(@Param("email") String email);


    // =========================
    // 👤 BUYER
    // =========================

    long countByBuyer_Email(String buyerEmail);

    @Query("""
        SELECT COALESCE(SUM(t.totalAmount), 0)
        FROM Transaction t
        WHERE t.buyer.email = :buyerEmail
    """)
    double getBuyerPayments(@Param("buyerEmail") String buyerEmail);
}