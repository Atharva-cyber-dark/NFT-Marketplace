package com.example.nft.market;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @EntityGraph(attributePaths = {"nft", "seller", "buyer"})
    List<Sale> findTop20ByOrderByIdDesc();
}
