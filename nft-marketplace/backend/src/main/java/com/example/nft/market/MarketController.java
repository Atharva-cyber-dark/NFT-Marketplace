package com.example.nft.market;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

import com.example.nft.market.MarketService.NftView;
import com.example.nft.market.MarketService.SaleView;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MarketController {

    private final MarketService market;
    private final Counter salesCounter;

    public MarketController(MarketService market, MeterRegistry metrics) {
        this.market = market;
        // Shows up in Prometheus as nft_sales_total
        this.salesCounter = metrics.counter("nft.sales");
    }

    @GetMapping("/nfts")
    public List<NftView> forSale(@RequestParam(defaultValue = "" + Long.MAX_VALUE) Long before) {
        return market.forSale(before);
    }

    @GetMapping("/nfts/mine")
    public List<NftView> mine(Principal principal) {
        return market.ownedBy(principal.getName());
    }

    @GetMapping("/sales")
    public List<SaleView> recentSales() {
        return market.recentSales();
    }

    @PostMapping("/nfts")
    @ResponseStatus(HttpStatus.CREATED)
    public NftView create(@Valid @RequestBody NewNft body, Principal principal) {
        return market.create(principal.getName(), body.name(), body.description(), body.imageUrl(), body.price());
    }

    @PostMapping("/nfts/{id}/list")
    public NftView list(@PathVariable Long id, @Valid @RequestBody PriceBody body, Principal principal) {
        return market.list(id, principal.getName(), body.price());
    }

    @PostMapping("/nfts/{id}/unlist")
    public NftView unlist(@PathVariable Long id, Principal principal) {
        return market.unlist(id, principal.getName());
    }

    @PostMapping("/nfts/{id}/buy")
    public NftView buy(@PathVariable Long id, @Valid @RequestBody PriceBody body, Principal principal) {
        NftView bought = market.buy(id, principal.getName(), body.price());
        salesCounter.increment();
        return bought;
    }

    public record NewNft(
            @NotBlank(message = "Enter a name")
            @Size(max = 80, message = "Name must be 80 characters or fewer")
            String name,
            @NotNull(message = "Enter a description")
            @Size(max = 500, message = "Description must be 500 characters or fewer")
            String description,
            @Size(max = 500, message = "Image link must be 500 characters or fewer")
            @Pattern(regexp = "https://\\S+", message = "Image link must start with https://")
            String imageUrl,
            @NotNull(message = "Enter a price")
            @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
            @DecimalMax(value = "1000000", message = "Price must be 1,000,000 or less")
            @Digits(integer = 7, fraction = 2, message = "Price can have at most 2 decimal places")
            BigDecimal price) {
    }

    public record PriceBody(
            @NotNull(message = "Enter a price")
            @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
            @DecimalMax(value = "1000000", message = "Price must be 1,000,000 or less")
            @Digits(integer = 7, fraction = 2, message = "Price can have at most 2 decimal places")
            BigDecimal price) {
    }
}
