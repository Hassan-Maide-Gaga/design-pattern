package com.badwallet.api.repository;

import com.badwallet.api.model.entity.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FactureRepository extends JpaRepository<Facture, Long> {

    List<Facture> findByWalletCodeAndPaidFalse(String walletCode);

    List<Facture> findByWalletCodeAndPaidFalseAndServiceName(String walletCode, String serviceName);

    @Query("SELECT f FROM Facture f WHERE f.walletCode = :walletCode AND f.paid = false AND f.dueDate BETWEEN :debut AND :fin")
    List<Facture> findUnpaidBetweenDates(@Param("walletCode") String walletCode,
                                         @Param("debut") LocalDate debut,
                                         @Param("fin") LocalDate fin);

    @Query("SELECT f FROM Facture f WHERE f.walletCode = :walletCode AND f.paid = false AND f.period = :period")
    List<Facture> findUnpaidByPeriod(@Param("walletCode") String walletCode,
                                     @Param("period") String period);

    boolean existsByReference(String reference);
}