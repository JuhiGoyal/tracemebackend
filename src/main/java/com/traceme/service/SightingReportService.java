package com.traceme.service;
import com.traceme.util.GeoUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.traceme.entity.MissingReport;
import com.traceme.entity.SightingReport;
import com.traceme.entity.User;
import com.traceme.repository.MissingReportRepository;
import com.traceme.repository.SightingReportRepository;
import com.traceme.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SightingReportService {

    private final SightingReportRepository sightingRepo;
    private final UserRepository userRepo;
    private final MissingReportRepository missingRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SightingReportService(SightingReportRepository sightingRepo, UserRepository userRepo, MissingReportRepository missingRepo) {
        this.sightingRepo = sightingRepo;
        this.userRepo = userRepo;
        this.missingRepo = missingRepo;
    }

    @Transactional
    public SightingReport create(SightingReport payload, String username) {
        User reporter = userRepo.findByUsername(username).orElseThrow(() -> new RuntimeException("Reporter not found"));
        payload.setReporter(reporter);
        SightingReport saved = sightingRepo.save(payload);

        // Run a simple smart-match (age/gender/geo) — naive scoring demonstration
        List<MissingReport> candidates = missingRepo.findAll();
        Map<MissingReport, Double> scores = new HashMap<>();

        for (MissingReport m : candidates) {
            double score = 0.0;
            // Trait-based: if traitsJson contains age/gender, compare
            try {
                JsonNode traits = objectMapper.readTree(payload.getTraitsJson() == null ? "{}" : payload.getTraitsJson());
                if (traits.has("gender") && m.getGender() != null) {
                    if (traits.get("gender").asText().equalsIgnoreCase(m.getGender().name())) score += 30;
                }
                if (traits.has("age")) {
                    int sightAge = traits.get("age").asInt();
                    if (m.getAgeMin() != null && m.getAgeMax() != null) {
                        if (sightAge >= m.getAgeMin() && sightAge <= m.getAgeMax()) score += 30;
                        else score += Math.max(0, 10 - Math.abs((m.getAgeMin()+m.getAgeMax())/2 - sightAge)/5);
                    }
                }
            } catch (Exception e) {
                // ignore trait parsing
            }

            // Geo proximity: simple lat-lng parse and haversine
            if (payload.getLocation() != null && m.getLocation() != null) {
                try {
                    String[] s1 = payload.getLocation().split(",");
                    String[] s2 = m.getLocation().split(",");
                    double lat1 = Double.parseDouble(s1[0]), lng1 = Double.parseDouble(s1[1]);
                    double lat2 = Double.parseDouble(s2[0]), lng2 = Double.parseDouble(s2[1]);
                    double distKm = GeoUtils.haversine(lat1, lng1, lat2, lng2);
                    // closer gets higher score
                    score += Math.max(0, 30 - distKm); // up to 30 points
                } catch (Exception e) {}
            }

            scores.put(m, score);
        }

        // pick top scoring
        List<Map.Entry<MissingReport, Double>> sorted = scores.entrySet().stream()
                .sorted(Map.Entry.<MissingReport, Double>comparingByValue().reversed())
                .collect(Collectors.toList());

        if (!sorted.isEmpty() && sorted.get(0).getValue() >= 40.0) { // threshold
            MissingReport best = sorted.get(0).getKey();
            saved.setMatchedReportId(best.getId());
            sightingRepo.save(saved);
            // TODO: create Alert entries / notify subscribers
        }

        return saved;
    }

    public List<MissingReport> getMatches(Long sightingId) {
        // For demo return top N ranked by naive scoring (reuse logic)
        SightingReport sr = sightingRepo.findById(sightingId).orElseThrow(() -> new RuntimeException("Sighting not found"));
        List<MissingReport> candidates = missingRepo.findAll();
        Map<MissingReport, Double> scores = new HashMap<>();
        for (MissingReport m : candidates) {
            double score = 0.0;
            try {
                JsonNode traits = objectMapper.readTree(sr.getTraitsJson() == null ? "{}" : sr.getTraitsJson());
                if (traits.has("gender") && m.getGender() != null) {
                    if (traits.get("gender").asText().equalsIgnoreCase(m.getGender().name())) score += 30;
                }
                if (traits.has("age")) {
                    int sightAge = traits.get("age").asInt();
                    if (m.getAgeMin() != null && m.getAgeMax() != null) {
                        if (sightAge >= m.getAgeMin() && sightAge <= m.getAgeMax()) score += 30;
                        else score += Math.max(0, 10 - Math.abs((m.getAgeMin()+m.getAgeMax())/2 - sightAge)/5);
                    }
                }
            } catch (Exception e) {}
            if (sr.getLocation() != null && m.getLocation() != null) {
                try {
                    String[] s1 = sr.getLocation().split(",");
                    String[] s2 = m.getLocation().split(",");
                    double lat1 = Double.parseDouble(s1[0]), lng1 = Double.parseDouble(s1[1]);
                    double lat2 = Double.parseDouble(s2[0]), lng2 = Double.parseDouble(s2[1]);
                    double distKm = GeoUtils.haversine(lat1, lng1, lat2, lng2);
                    score += Math.max(0, 30 - distKm);
                } catch (Exception e) {}
            }
            scores.put(m, score);
        }

        return scores.entrySet().stream()
                .sorted(Map.Entry.<MissingReport, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(10)
                .collect(Collectors.toList());
    }
}
