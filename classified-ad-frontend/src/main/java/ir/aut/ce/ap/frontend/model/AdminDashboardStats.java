package ir.aut.ce.ap.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminDashboardStats {
    private long totalUsers;
    private long totalAds;
    private long pendingAds;
    private long totalAdminReviews;

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalAds() { return totalAds; }
    public void setTotalAds(long totalAds) { this.totalAds = totalAds; }

    public long getPendingAds() { return pendingAds; }
    public void setPendingAds(long pendingAds) { this.pendingAds = pendingAds; }

    public long getTotalAdminReviews() { return totalAdminReviews; }
    public void setTotalAdminReviews(long totalAdminReviews) { this.totalAdminReviews = totalAdminReviews; }
}