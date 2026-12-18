package ru.bubnov.planner.service;

public record Statistics(int total, int done, int overdue) {

    public int donePercent() {
        return total == 0 ? 0 : done * 100 / total;
    }
}
