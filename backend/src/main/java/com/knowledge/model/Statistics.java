package com.knowledge.model;

public class Statistics {
    private Long totalDocuments;
    private Long publishedDocuments;
    private Long pendingApproval;
    private Long expiredDocuments;
    private Long archivedDocuments;
    private Double approvalRate;
    private Integer totalViews;
    private Integer totalFavorites;

    public Long getTotalDocuments() { return totalDocuments; }
    public void setTotalDocuments(Long totalDocuments) { this.totalDocuments = totalDocuments; }
    public Long getPublishedDocuments() { return publishedDocuments; }
    public void setPublishedDocuments(Long publishedDocuments) { this.publishedDocuments = publishedDocuments; }
    public Long getPendingApproval() { return pendingApproval; }
    public void setPendingApproval(Long pendingApproval) { this.pendingApproval = pendingApproval; }
    public Long getExpiredDocuments() { return expiredDocuments; }
    public void setExpiredDocuments(Long expiredDocuments) { this.expiredDocuments = expiredDocuments; }
    public Long getArchivedDocuments() { return archivedDocuments; }
    public void setArchivedDocuments(Long archivedDocuments) { this.archivedDocuments = archivedDocuments; }
    public Double getApprovalRate() { return approvalRate; }
    public void setApprovalRate(Double approvalRate) { this.approvalRate = approvalRate; }
    public Integer getTotalViews() { return totalViews; }
    public void setTotalViews(Integer totalViews) { this.totalViews = totalViews; }
    public Integer getTotalFavorites() { return totalFavorites; }
    public void setTotalFavorites(Integer totalFavorites) { this.totalFavorites = totalFavorites; }
}
