package com.knowledge.service;

import com.knowledge.model.*;
import com.knowledge.model.dto.ApprovalDto;
import com.knowledge.model.enums.DocumentStatus;
import com.knowledge.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    @Autowired
    private DataStorage dataStorage;

    public Document createDocument(Document document) {
        document.setId(dataStorage.generateId());
        document.setStatus(DocumentStatus.DRAFT);
        document.setVersion(1);
        document.setCreatedAt(LocalDateTime.now());
        document.setUpdatedAt(LocalDateTime.now());
        document.setViewCount(0);
        document.setFavoriteCount(0);
        dataStorage.getDocuments().put(document.getId(), document);
        return document;
    }

    public Document updateDocument(String id, Document updated) {
        Document existing = dataStorage.getDocuments().get(id);
        if (existing == null) {
            return null;
        }
        if (existing.getStatus() == DocumentStatus.ARCHIVED) {
            throw new RuntimeException("归档文档不能修改");
        }
        existing.setTitle(updated.getTitle());
        existing.setContent(updated.getContent());
        existing.setCategoryId(updated.getCategoryId());
        existing.setTags(updated.getTags());
        existing.setVisibleDepartments(updated.getVisibleDepartments());
        existing.setExpiryDate(updated.getExpiryDate());
        existing.setUpdatedAt(LocalDateTime.now());
        return existing;
    }

    public Document submitForApproval(String id) {
        Document document = dataStorage.getDocuments().get(id);
        if (document == null) {
            return null;
        }
        document.setStatus(DocumentStatus.PENDING_APPROVAL);
        document.setUpdatedAt(LocalDateTime.now());
        return document;
    }

    public Document approveDocument(ApprovalDto dto) {
        Document document = dataStorage.getDocuments().get(dto.getDocumentId());
        if (document == null) {
            return null;
        }
        if (dto.getApproved()) {
            DocumentVersion version = new DocumentVersion();
            version.setId(dataStorage.generateId());
            version.setDocumentId(document.getId());
            version.setVersion(document.getVersion());
            version.setTitle(document.getTitle());
            version.setContent(document.getContent());
            version.setAuthorId(document.getAuthorId());
            version.setAuthorName(document.getAuthorName());
            version.setCreatedAt(LocalDateTime.now());
            version.setChangeLog("版本 " + document.getVersion() + " 发布");
            dataStorage.getDocumentVersions().put(version.getId(), version);
            
            document.getVersionHistory().add(version.getId());
            document.setCurrentVersionId(version.getId());
            document.setStatus(DocumentStatus.APPROVED);
            document.setPublishedAt(LocalDateTime.now());
        } else {
            document.setStatus(DocumentStatus.REJECTED);
        }
        document.setReviewerId(dto.getReviewerId());
        document.setReviewerName(dto.getReviewerName());
        document.setApprovalComment(dto.getComment());
        document.setReviewedAt(LocalDateTime.now());
        document.setUpdatedAt(LocalDateTime.now());
        return document;
    }

    public Document createNewVersion(String id, String changeLog) {
        Document document = dataStorage.getDocuments().get(id);
        if (document == null) {
            return null;
        }
        if (document.getStatus() == DocumentStatus.ARCHIVED) {
            throw new RuntimeException("归档文档不能创建新版本");
        }
        DocumentVersion version = new DocumentVersion();
        version.setId(dataStorage.generateId());
        version.setDocumentId(document.getId());
        version.setVersion(document.getVersion());
        version.setTitle(document.getTitle());
        version.setContent(document.getContent());
        version.setAuthorId(document.getAuthorId());
        version.setAuthorName(document.getAuthorName());
        version.setCreatedAt(LocalDateTime.now());
        version.setChangeLog(changeLog != null && !changeLog.isEmpty() ? changeLog : "版本 " + document.getVersion() + " 更新");
        dataStorage.getDocumentVersions().put(version.getId(), version);
        document.getVersionHistory().add(version.getId());
        document.setVersion(document.getVersion() + 1);
        document.setStatus(DocumentStatus.DRAFT);
        document.setUpdatedAt(LocalDateTime.now());
        return document;
    }

    public Document offShelf(String id) {
        Document document = dataStorage.getDocuments().get(id);
        if (document == null) {
            return null;
        }
        document.setStatus(DocumentStatus.OFF_SHELF);
        document.setUpdatedAt(LocalDateTime.now());
        return document;
    }

    public Document archive(String id) {
        Document document = dataStorage.getDocuments().get(id);
        if (document == null) {
            return null;
        }
        document.setStatus(DocumentStatus.ARCHIVED);
        document.setUpdatedAt(LocalDateTime.now());
        return document;
    }

    public Document getDocument(String id) {
        Document doc = dataStorage.getDocuments().get(id);
        if (doc != null && doc.getStatus() == DocumentStatus.APPROVED) {
            doc.setViewCount(doc.getViewCount() + 1);
        }
        return doc;
    }

    public List<Document> getAllDocuments() {
        return new ArrayList<>(dataStorage.getDocuments().values());
    }

    public List<Document> searchDocuments(String keyword, String categoryId, String tag, String status, String userDepartment) {
        return dataStorage.getDocuments().values().stream()
                .filter(doc -> {
                    if (keyword != null && !keyword.isEmpty()) {
                        boolean match = doc.getTitle().contains(keyword) || 
                                        doc.getContent().contains(keyword);
                        if (!match) return false;
                    }
                    if (categoryId != null && !categoryId.isEmpty()) {
                        if (!categoryId.equals(doc.getCategoryId())) return false;
                    }
                    if (tag != null && !tag.isEmpty()) {
                        if (!doc.getTags().contains(tag)) return false;
                    }
                    if (status != null && !status.isEmpty()) {
                        if (!status.equals(doc.getStatus().name())) return false;
                    }
                    if (doc.getStatus() == DocumentStatus.APPROVED && doc.getVisibleDepartments() != null && !doc.getVisibleDepartments().isEmpty()) {
                        if (!doc.getVisibleDepartments().contains(userDepartment) && !doc.getVisibleDepartments().contains("所有部门")) {
                            return false;
                        }
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    public List<DocumentVersion> getVersionHistory(String documentId) {
        return dataStorage.getDocumentVersions().values().stream()
                .filter(v -> v.getDocumentId().equals(documentId))
                .sorted((a, b) -> b.getVersion().compareTo(a.getVersion()))
                .collect(Collectors.toList());
    }

    @Scheduled(cron = "0 0 9 * * ?")
    public void checkExpiryDates() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderThreshold = now.plusDays(7);
        dataStorage.getDocuments().values().stream()
                .filter(doc -> doc.getStatus() == DocumentStatus.APPROVED)
                .filter(doc -> doc.getExpiryDate() != null)
                .filter(doc -> doc.getExpiryDate().isBefore(reminderThreshold))
                .forEach(doc -> {
                    String authorId = doc.getAuthorId();
                    dataStorage.getExpiryReminders().computeIfAbsent(authorId, k -> new ArrayList<>())
                            .add(doc.getId() + ": " + doc.getTitle() + " 即将过期");
                });
    }

    public Statistics getStatistics() {
        Statistics stats = new Statistics();
        List<Document> allDocs = new ArrayList<>(dataStorage.getDocuments().values());
        stats.setTotalDocuments((long) allDocs.size());
        stats.setPublishedDocuments(allDocs.stream().filter(d -> d.getStatus() == DocumentStatus.APPROVED).count());
        stats.setPendingApproval(allDocs.stream().filter(d -> d.getStatus() == DocumentStatus.PENDING_APPROVAL).count());
        stats.setArchivedDocuments(allDocs.stream().filter(d -> d.getStatus() == DocumentStatus.ARCHIVED).count());
        LocalDateTime now = LocalDateTime.now();
        stats.setExpiredDocuments(allDocs.stream().filter(d -> d.getExpiryDate() != null && d.getExpiryDate().isBefore(now)).count());
        long totalApprovals = allDocs.stream().filter(d -> d.getStatus() == DocumentStatus.APPROVED || d.getStatus() == DocumentStatus.REJECTED).count();
        long approvedCount = allDocs.stream().filter(d -> d.getStatus() == DocumentStatus.APPROVED).count();
        stats.setApprovalRate(totalApprovals > 0 ? (double) approvedCount / totalApprovals * 100 : 0.0);
        stats.setTotalViews(allDocs.stream().mapToInt(Document::getViewCount).sum());
        stats.setTotalFavorites(allDocs.stream().mapToInt(Document::getFavoriteCount).sum());
        return stats;
    }

    public boolean toggleFavorite(String userId, String documentId) {
        User user = dataStorage.getUsers().get(userId);
        Document doc = dataStorage.getDocuments().get(documentId);
        if (user == null || doc == null) {
            return false;
        }
        if (user.getFavoriteDocuments().contains(documentId)) {
            user.getFavoriteDocuments().remove(documentId);
            doc.setFavoriteCount(Math.max(0, doc.getFavoriteCount() - 1));
            return false;
        } else {
            user.getFavoriteDocuments().add(documentId);
            doc.setFavoriteCount(doc.getFavoriteCount() + 1);
            return true;
        }
    }

    public List<String> getExpiryReminders(String userId) {
        return dataStorage.getExpiryReminders().getOrDefault(userId, new ArrayList<>());
    }
}
