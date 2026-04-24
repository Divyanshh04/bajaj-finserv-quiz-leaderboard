package com.divyansh;

import com.divyansh.service.QuizService;

import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {

        QuizService service = new QuizService();

        // Step 1: Fetch events
        List<com.divyansh.model.Event> events = service.fetchAllEvents();

        // Step 2: Process scores
        Map<String, Integer> scores = service.processScores(events);

        // Step 3: Sort leaderboard
        List<Map.Entry<String, Integer>> leaderboard = new ArrayList<>(scores.entrySet());
        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        int total = 0;

        System.out.println("\nLeaderboard:");

        for (Map.Entry<String, Integer> entry : leaderboard) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
            total += entry.getValue();
        }

        System.out.println("Total Score: " + total);

        // Step 4: Submit
        service.submitLeaderboard(scores);
    }
}