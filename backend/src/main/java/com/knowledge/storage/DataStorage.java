package com.knowledge.storage;

import com.knowledge.model.*;
import com.knowledge.model.enums.DocumentStatus;
import com.knowledge.model.enums.UserRole;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStorage {
    private final Map<String, Document> documents = new ConcurrentHashMap<>();
    private final Map<String, DocumentVersion> documentVersions = new ConcurrentHashMap<>();
    private final Map<String, Category> categories = new ConcurrentHashMap<>();
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, List<String>> expiryReminders = new ConcurrentHashMap<>();

    @PostConstruct
    public void initData() {
        User admin = new User();
        admin.setId("1");
        admin.setUsername("admin");
        admin.setName("管理员");
        admin.setDepartment("IT部");
        admin.setRole(UserRole.ADMIN);
        users.put("1", admin);

        User reviewer = new User();
        reviewer.setId("2");
        reviewer.setUsername("reviewer");
        reviewer.setName("审核员");
        reviewer.setDepartment("质量管理部");
        reviewer.setRole(UserRole.REVIEWER);
        users.put("2", reviewer);

        User employee = new User();
        employee.setId("3");
        employee.setUsername("employee");
        employee.setName("员工");
        employee.setDepartment("技术部");
        employee.setRole(UserRole.EMPLOYEE);
        users.put("3", employee);

        Category cat1 = new Category();
        cat1.setId("1");
        cat1.setName("技术文档");
        cat1.setDescription("技术相关文档");
        cat1.setVisibleDepartments(Arrays.asList("技术部", "IT部"));
        categories.put("1", cat1);

        Category cat2 = new Category();
        cat2.setId("2");
        cat2.setName("管理制度");
        cat2.setDescription("公司管理制度文档");
        cat2.setVisibleDepartments(Arrays.asList("所有部门"));
        categories.put("2", cat2);

        Category cat3 = new Category();
        cat3.setId("3");
        cat3.setName("培训资料");
        cat3.setDescription("员工培训相关资料");
        cat3.setVisibleDepartments(Arrays.asList("人力资源部", "技术部"));
        categories.put("3", cat3);
    }

    public Map<String, Document> getDocuments() {
        return documents;
    }

    public Map<String, DocumentVersion> getDocumentVersions() {
        return documentVersions;
    }

    public Map<String, Category> getCategories() {
        return categories;
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public Map<String, List<String>> getExpiryReminders() {
        return expiryReminders;
    }

    public String generateId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
