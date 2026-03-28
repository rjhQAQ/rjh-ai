package com.example.rjhai.demo.model;

import java.util.List;

public class TravelPlan {
    private String destination; // 目的地
    private int days;           // 天数
    private List<String> spots; // 景点列表
    private int budget;         // 预算

    public TravelPlan() {
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public List<String> getSpots() {
        return spots;
    }

    public void setSpots(List<String> spots) {
        this.spots = spots;
    }

    public int getBudget() {
        return budget;
    }

    public void setBudget(int budget) {
        this.budget = budget;
    }
}
