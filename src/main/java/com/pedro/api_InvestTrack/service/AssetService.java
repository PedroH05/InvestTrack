package com.pedro.api_InvestTrack.service;

import com.pedro.api_InvestTrack.model.Asset;
import com.pedro.api_InvestTrack.repository.AssetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

@Service
public class AssetService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private AssetRepository assetRepository;

    @Scheduled(fixedRate = 1800000)
    public void updateAllPrices() {
        System.out.println("Iniciando atualização automática de preços...");
        List<Asset> assets = assetRepository.findAll();

        for (Asset asset : assets) {
            Double newPrice = getRealTimePrice(asset.getTicker());
            if (newPrice > 0) {
                asset.setCurrentPrice(newPrice);
                assetRepository.save(asset);
                System.out.println("Atualizado: " + asset.getTicker() + " para R$ " + newPrice);
            }
        }
    }

    public Double getRealTimePrice(String ticker) {
        String url = "https://brapi.dev/api/quote/" + ticker;

        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            List<Map<String, Object>> results = (List<Map<String, Object>>) response.get("results");

            Map<String, Object> data = results.get(0);

            return (Double) data.get("regularMarketPrice");
        } catch (Exception e) {
            System.err.println("Erro ao buscar preço: " + e.getMessage());
            return 0.0;
        }
    }

    public Map<String, Double> getPortfolioSummary() {
        List<Asset> assets = assetRepository.findAll();

        double totalInvested = assets.stream().mapToDouble(Asset::getTotalValue).sum();
        double totalProfit = assets.stream().mapToDouble(Asset::getProfitLoss).sum();

        Map<String, Double> summary = new HashMap<>();
        summary.put("totalPortfolioValue", totalInvested);
        summary.put("totalProfitLoss", totalProfit);

        return summary;
    }
}