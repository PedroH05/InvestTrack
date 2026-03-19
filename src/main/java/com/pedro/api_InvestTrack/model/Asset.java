package com.pedro.api_InvestTrack.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "tab_assets")
public class Asset {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    @Column(name ="id_assets")
    private Long id;

    @NotBlank(message = "O ticker é obrigatorio.")
    @Column(length = 255, nullable = false, unique = true)
    private String ticker;

    @Column(length = 255, nullable = false)
    private String name;

    @Column(length = 255, nullable = false)
    private String type;

    @Column(length = 255, nullable = false)
    private String sector;

    @Column(name = "current_price")
    private Double currentPrice;

    @Min(value = 0, message = "A quantidade não pode ser negativa.")
    @Column(name = "quantity")
    private Integer quantity;

    @Positive(message = "O preço médio deve maior que zero.")
    @Column(name = "average_price")
    private Double averagePrice;

    public Double getTotalValue() {
        if (currentPrice == null || quantity == null) {
            return 0.0;
        }
        return currentPrice * quantity;
    }

    public Double getProfitLoss() {
        if (currentPrice == null || averagePrice == null || quantity == null) {
            return 0.0;
        }
        return (currentPrice - averagePrice) * quantity;
    }
}
