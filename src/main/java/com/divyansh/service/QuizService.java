package com.divyansh.service;

import com.divyansh.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public class QuizService {

    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    private static final String REG_NO = "RA2311003010369";

    // ================= FETCH EVENTS =================
    public List<Event> fetchAllEvents() throws Exception {
        List<Event> allEvents = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();

        for (int i = 0; i < 10; i++) {

            int attempts = 0;
            boolean success = false;

            while (!success && attempts < 3) {
                try {
                    String urlStr = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + i;
                    URL url = new URL(urlStr);

                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");

                    int status = conn.getResponseCode();

                    if (status != 200) {
                        throw new RuntimeException("HTTP Error: " + status);
                    }

                    ApiResponse response = mapper.readValue(conn.getInputStream(), ApiResponse.class);

                    allEvents.addAll(response.events);

                    System.out.println("Fetched poll " + i);

                    success = true;

                    Thread.sleep(5000);

                } catch (Exception e) {
                    attempts++;
                    System.out.println("Retry " + attempts + " for poll " + i);
                    Thread.sleep(3000);
                }
            }

            if (!success) {
                System.out.println("Skipping poll " + i + " after retries");
            }
        }

        return allEvents;
    }

    // ================= PROCESS SCORES =================
    public Map<String, Integer> processScores(List<Event> events) {

        Set<String> seen = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();

        for (Event e : events) {

            String key = e.roundId + "-" + e.participant;

            if (seen.contains(key)) continue;

            seen.add(key);

            scores.put(e.participant,
                    scores.getOrDefault(e.participant, 0) + e.score);
        }

        return scores;
    }

    // ================= SUBMIT LEADERBOARD =================
    public void submitLeaderboard(Map<String, Integer> scores) throws Exception {

        String submitUrl = BASE_URL + "/quiz/submit";

        List<Map.Entry<String, Integer>> list = new ArrayList<>(scores.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());

        List<LeaderboardEntry> leaderboard = new ArrayList<>();
        for (Map.Entry<String, Integer> e : list) {
            leaderboard.add(new LeaderboardEntry(e.getKey(), e.getValue()));
        }

        SubmitRequest requestBody = new SubmitRequest(REG_NO, leaderboard);

        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(requestBody);

        int attempts = 0;
        boolean success = false;

        while (!success && attempts < 3) {
            try {
                URL url = new URL(submitUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                try (var os = conn.getOutputStream()) {
                    byte[] input = json.getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                int status = conn.getResponseCode();

                if (status != 200) {
                    throw new RuntimeException("HTTP Error: " + status);
                }

                var response = mapper.readTree(conn.getInputStream());

                System.out.println("\nSubmission Response:");
                System.out.println(response.toPrettyString());

                success = true;

            } catch (Exception e) {
                attempts++;
                System.out.println("Retrying submission... Attempt " + attempts);
                Thread.sleep(3000);
            }
        }

        if (!success) {
            System.out.println("Submission failed after retries.");
        }
    }
}