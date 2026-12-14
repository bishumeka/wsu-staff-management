package edu.wsu.hr.model;

import java.math.BigDecimal;

public class Position {

    private int positionId;
    private String positionTitle;
    private BigDecimal baseSalary;
    private String employmentType;
    private String description;

    public Position() {
    }

    public Position(int positionId, String positionTitle, BigDecimal baseSalary, String employmentType, String description) {
        this.positionId = positionId;
        this.positionTitle = positionTitle;
        this.baseSalary = baseSalary;
        this.employmentType = employmentType;
        this.description = description;
    }

    public int getPositionId() {
        return positionId;
    }

    public void setPositionId(int positionId) {
        this.positionId = positionId;
    }

    public String getPositionTitle() {
        return positionTitle;
    }

    public void setPositionTitle(String positionTitle) {
        this.positionTitle = positionTitle;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(BigDecimal baseSalary) {
        this.baseSalary = baseSalary;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return positionTitle + " (" + employmentType + ")";
    }
}