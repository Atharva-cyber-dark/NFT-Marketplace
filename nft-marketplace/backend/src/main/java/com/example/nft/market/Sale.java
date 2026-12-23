package com.example.nft.market;

import java.math.BigDecimal;
import java.time.Instant;

import com.example.nft.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Nft nft;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser seller;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser buyer;

    private BigDecimal price;
    private Instant soldAt;

    protected Sale() {
    }

    public Sale(Nft nft, AppUser seller, AppUser buyer, BigDecimal price) {
        this.nft = nft;
        this.seller = seller;
        this.buyer = buyer;
        this.price = price;
        this.soldAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Nft getNft() {
        return nft;
    }

    public AppUser getSeller() {
        return seller;
    }

    public AppUser getBuyer() {
        return buyer;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Instant getSoldAt() {
        return soldAt;
    }
}
