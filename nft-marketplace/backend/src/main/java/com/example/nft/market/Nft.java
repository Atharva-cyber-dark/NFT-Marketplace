package com.example.nft.market;

import java.math.BigDecimal;

import com.example.nft.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;

@Entity
public class Nft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private boolean listed;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser owner;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser creator;

    /** Stops the same NFT from being sold twice at the same moment. */
    @Version
    private long version;

    protected Nft() {
    }

    public Nft(String name, String description, String imageUrl, BigDecimal price, AppUser creator) {
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.price = price;
        this.listed = true;
        this.owner = creator;
        this.creator = creator;
    }

    public void list(BigDecimal newPrice) {
        this.price = newPrice;
        this.listed = true;
    }

    public void unlist() {
        this.listed = false;
    }

    public void transferTo(AppUser buyer) {
        this.owner = buyer;
        this.listed = false;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isListed() {
        return listed;
    }

    public AppUser getOwner() {
        return owner;
    }

    public AppUser getCreator() {
        return creator;
    }
}
