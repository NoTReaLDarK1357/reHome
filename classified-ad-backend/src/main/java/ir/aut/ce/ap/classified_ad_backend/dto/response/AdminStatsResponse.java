package ir.aut.ce.ap.classified_ad_backend.dto.response;

public class AdminStatsResponse {
    private long totalUsers;
    private long totalAds;
    private long pendingAds;
    private long totalAdminReviews;

    public AdminStatsResponse(long totalUsers, long totalAds, long pendingAds, long totalAdminReviews) {
        this.totalUsers = totalUsers;
        this.totalAds = totalAds;
        this.pendingAds = pendingAds;
        this.totalAdminReviews = totalAdminReviews;
    }

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalAds() { return totalAds; }
    public void setTotalAds(long totalAds) { this.totalAds = totalAds; }

    public long getPendingAds() { return pendingAds; }
    public void setPendingAds(long pendingAds) { this.pendingAds = pendingAds; }

    public long getTotalAdminReviews() { return totalAdminReviews; }
    public void setTotalAdminReviews(long totalAdminReviews) { this.totalAdminReviews = totalAdminReviews; }
}   