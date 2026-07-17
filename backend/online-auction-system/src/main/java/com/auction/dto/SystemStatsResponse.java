package com.auction.dto;

public class SystemStatsResponse {
    private long totalUsers;
    private long totalAuctions;
    private long totalBids;

    public SystemStatsResponse() {}

    public SystemStatsResponse(long totalUsers, long totalAuctions, long totalBids) {
        this.totalUsers = totalUsers;
        this.totalAuctions = totalAuctions;
        this.totalBids = totalBids;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalAuctions() {
        return totalAuctions;
    }

    public void setTotalAuctions(long totalAuctions) {
        this.totalAuctions = totalAuctions;
    }

    public long getTotalBids() {
        return totalBids;
    }

    public void setTotalBids(long totalBids) {
        this.totalBids = totalBids;
    }
}
