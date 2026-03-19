package com.pedro.api_InvestTrack.controller;

import com.pedro.api_InvestTrack.model.Asset;
import com.pedro.api_InvestTrack.repository.AssetRepository;
import com.pedro.api_InvestTrack.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/assets")
public class AssetController {

    @Autowired
    private AssetService assetService;

    @Autowired
    private AssetRepository assetRepository;

    @PostMapping
    // O @Valid garante que as regras do Model (Asset) sejam obedecidas
    public ResponseEntity<Asset> create(@Valid @RequestBody Asset asset) {
        Asset savedAsset = assetRepository.save(asset);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedAsset);
    }

    @GetMapping
    public ResponseEntity<List<Asset>> getAll() {
        return ResponseEntity.ok(assetRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Asset> getById(@PathVariable Long id) {
        return assetRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
       if (!assetRepository.existsById(id)) {
           return ResponseEntity.notFound().build();
       }
       assetRepository.deleteById(id);
       return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    // Também adicione @Valid no PUT para garantir que não editem com dados errados
    public ResponseEntity<Asset> update(@PathVariable Long id, @Valid @RequestBody Asset assetDetails){
        return assetRepository.findById(id)
                .map(asset -> {
                    asset.setTicker(assetDetails.getTicker());
                    asset.setName(assetDetails.getName());
                    asset.setType(assetDetails.getType());
                    asset.setSector(assetDetails.getSector());
                    asset.setQuantity(assetDetails.getQuantity());
                    asset.setAveragePrice(assetDetails.getAveragePrice());

                    Asset updated = assetRepository.save(asset);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/ticker/{ticker}")
    public ResponseEntity<Asset> getByTicker(@PathVariable String ticker) {
        return assetRepository.findByTicker(ticker)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/update-price")
    public ResponseEntity<Asset> updatePrice(@PathVariable Long id) {
        return assetRepository.findById(id).map(asset -> {

            Double price = assetService.getRealTimePrice(asset.getTicker());

            asset.setCurrentPrice(price);
            Asset updated = assetRepository.save(asset);

            return ResponseEntity.ok(updated);
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Double>> getSummary() {
        return ResponseEntity.ok(assetService.getPortfolioSummary());
    }
}
