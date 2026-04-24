package com.divyansh.model;

import java.util.List;

public class SubmitRequest {
    public String regNo;
    public List<LeaderboardEntry> leaderboard;

    public SubmitRequest(String regNo, List<LeaderboardEntry> leaderboard) {
        this.regNo = regNo;
        this.leaderboard = leaderboard;
    }
}