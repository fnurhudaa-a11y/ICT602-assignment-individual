package com.example.assigment1;

public class Bill {

    private int id;
    private String month;
    private int units;
    private double rebate;
    private double totalCharges;
    private double finalCost;

    // Constructor
    public Bill(int id, String month, int units,
                double rebate, double totalCharges, double finalCost) {

        this.id = id;
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getMonth() {
        return month;
    }

    public int getUnits() {
        return units;
    }

    public double getRebate() {
        return rebate;
    }

    public double getTotalCharges() {
        return totalCharges;
    }

    public double getFinalCost() {
        return finalCost;
    }

    // Setters
    public void setMonth(String month) {
        this.month = month;
    }

    public void setUnits(int units) {
        this.units = units;
    }

    public void setRebate(double rebate) {
        this.rebate = rebate;
    }

    public void setTotalCharges(double totalCharges) {
        this.totalCharges = totalCharges;
    }

    public void setFinalCost(double finalCost) {
        this.finalCost = finalCost;
    }
}