package com.example.nft.market;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.example.nft.user.AppUser;
import com.example.nft.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MarketService {

    private final NftRepository nfts;
    private final SaleRepository sales;
    private final UserRepository users;

    public MarketService(NftRepository nfts, SaleRepository sales, UserRepository users) {
        this.nfts = nfts;
        this.sales = sales;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<NftView> forSale(Long before) {
        return nfts.findTop12ByListedTrueAndIdLessThanOrderByIdDesc(before).stream().map(NftView::of).toList();
    }

    @Transactional(readOnly = true)
    public List<NftView> ownedBy(String username) {
        return nfts.findByOwnerUsernameOrderByIdDesc(username).stream().map(NftView::of).toList();
    }

    @Transactional(readOnly = true)
    public List<SaleView> recentSales() {
        return sales.findTop20ByOrderByIdDesc().stream().map(SaleView::of).toList();
    }

    @Transactional
    public NftView create(String username, String name, String description, String imageUrl, BigDecimal price) {
        return NftView.of(nfts.save(new Nft(name, description, imageUrl, price, findUser(username))));
    }

    @Transactional
    public NftView list(Long id, String username, BigDecimal price) {
        Nft nft = findOwnedNft(id, username);
        nft.list(price);
        return NftView.of(nft);
    }

    @Transactional
    public NftView unlist(Long id, String username) {
        Nft nft = findOwnedNft(id, username);
        nft.unlist();
        return NftView.of(nft);
    }

    /**
     * Moves the coins, records the sale and changes the owner in one transaction: all of it happens or none.
     * The buyer sends the price they saw, so a last-second price change can never overcharge them.
     */
    @Transactional
    public NftView buy(Long id, String username, BigDecimal expectedPrice) {
        Nft nft = findNft(id);
        AppUser seller = nft.getOwner();
        AppUser buyer = findUser(username);
        BigDecimal price = nft.getPrice();

        if (seller.getId().equals(buyer.getId())) {
            throw conflict("You already own this NFT");
        }
        if (!nft.isListed()) {
            throw conflict("This NFT is no longer for sale");
        }
        if (price.compareTo(expectedPrice) != 0) {
            throw conflict("The price has changed. Please check the new price.");
        }
        if (users.debit(buyer.getId(), price) == 0) {
            throw conflict("You do not have enough coins");
        }
        users.credit(seller.getId(), price);
        sales.save(new Sale(nft, seller, buyer, price));
        nft.transferTo(buyer);
        return NftView.of(nft);
    }

    private Nft findNft(Long id) {
        return nfts.findWithPeopleById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "NFT not found"));
    }

    private Nft findOwnedNft(Long id, String username) {
        Nft nft = findNft(id);
        if (!nft.getOwner().getUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can do this");
        }
        return nft;
    }

    private AppUser findUser(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private static ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    public record NftView(Long id, String name, String description, String imageUrl, BigDecimal price,
            boolean listed, String owner, String creator) {

        static NftView of(Nft nft) {
            return new NftView(nft.getId(), nft.getName(), nft.getDescription(), nft.getImageUrl(), nft.getPrice(),
                    nft.isListed(), nft.getOwner().getUsername(), nft.getCreator().getUsername());
        }
    }

    public record SaleView(Long id, Long nftId, String nftName, String seller, String buyer, BigDecimal price,
            Instant soldAt) {

        static SaleView of(Sale sale) {
            return new SaleView(sale.getId(), sale.getNft().getId(), sale.getNft().getName(),
                    sale.getSeller().getUsername(), sale.getBuyer().getUsername(), sale.getPrice(), sale.getSoldAt());
        }
    }
}
