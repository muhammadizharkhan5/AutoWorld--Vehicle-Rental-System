package com.vehiclerental.services;

import com.vehiclerental.dao.ReportDAO;

import java.util.List;
import java.util.Map;

public class ReportService {

    private final ReportDAO reportDAO = new ReportDAO();

    public Map<String, Object> getDashboardMetrics() {
        return reportDAO.getDashboardMetrics();
    }

    public List<Object[]> getRecentTransactions(int limit) {
        return reportDAO.getRecentTransactions(limit);
    }
}