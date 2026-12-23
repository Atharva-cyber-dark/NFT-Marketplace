package com.example.nft.market;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NftRepository extends JpaRepository<Nft, Long> {

    /** One page of NFTs for sale, newest first, older than the given id. */
    @EntityGraph(attributePaths = {"owner", "creator"})
    List<Nft> findTop12ByListedTrueAndIdLessThanOrderByIdDesc(Long before);

    @EntityGraph(attributePaths = {"owner", "creator"})
    List<Nft> findByOwnerUsernameOrderByIdDesc(String username);

    @EntityGraph(attributePaths = {"owner", "creator"})
    Optional<Nft> findWithPeopleById(Long id);
}
