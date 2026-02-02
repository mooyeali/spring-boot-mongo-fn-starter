package cn.com.mooyea.mongo.example;

import cn.com.mooyea.mongo.entity.MongoEntity;

/**
 * 示例用户实体类
 * 演示如何使用MongoEntity注解和基本字段定义
 *
 * @author Mooyeali
 */
@MongoEntity(collection = "users")
public class User {
    private String id;
    private String name;
    private Integer age;
    private String email;
    private String phone;
    private Long createdAt;
    private Boolean active;

    public User() {}

    public User(String name, Integer age, String email) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.createdAt = System.currentTimeMillis();
        this.active = true;
    }

    // Getter 和 Setter 方法
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", createdAt=" + createdAt +
                ", active=" + active +
                '}';
    }
}