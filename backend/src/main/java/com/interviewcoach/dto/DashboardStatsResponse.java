package com.interviewcoach.dto;

/**
 * Dashboard Stats Response DTO
 *
 * Returns interview statistics for the dashboard.
 */
public class DashboardStatsResponse {

    private int interviewsTaken;
    private int lastScore;
    private int bestScore;

    public DashboardStatsResponse() {
    }

    public DashboardStatsResponse(int interviewsTaken, int lastScore, int bestScore) {
        this.interviewsTaken = interviewsTaken;
        this.lastScore = lastScore;
        this.bestScore = bestScore;
    }

    public int getInterviewsTaken() {
        return interviewsTaken;
    }

    public void setInterviewsTaken(int interviewsTaken) {
        this.interviewsTaken = interviewsTaken;
    }

    public int getLastScore() {
        return lastScore;
    }

    public void setLastScore(int lastScore) {
        this.lastScore = lastScore;
    }

    public int getBestScore() {
        return bestScore;
    }

    public void setBestScore(int bestScore) {
        this.bestScore = bestScore;
    }
}
