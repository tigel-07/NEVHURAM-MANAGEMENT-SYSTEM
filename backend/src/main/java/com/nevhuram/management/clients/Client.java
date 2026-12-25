package com.nevhuram.management.clients;

import java.time.Instant;
import java.util.UUID;
import com.nevhuram.management.users.StaffAccount;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "client")
public class Client {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(nullable = false, length = 64)
    private String phone;
    @Column(length = 254)
    private String email;
    @Column(length = 500)
    private String address;
    @Column(length = 5000)
    private String notes;
    private Instant archivedAt;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "archived_by_id")
    private StaffAccount archivedBy;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by_id", nullable = false, updatable = false)
    private StaffAccount createdBy;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "updated_by_id", nullable = false)
    private StaffAccount updatedBy;
    @CreationTimestamp @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp @Column(nullable = false)
    private Instant updatedAt;

    protected Client() { }
    public Client(String name, String phone, String email, String address, String notes, StaffAccount creator) {
        this.name = name; this.phone = phone; this.email = email; this.address = address; this.notes = notes;
        this.createdBy = creator; this.updatedBy = creator;
    }
    public void update(String name, String phone, String email, String address, String notes, StaffAccount editor) {
        this.name = name; this.phone = phone; this.email = email; this.address = address; this.notes = notes; this.updatedBy = editor;
    }
    public void archive(StaffAccount editor) { if (archivedAt == null) { archivedAt = Instant.now(); archivedBy = editor; updatedBy = editor; } }
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getNotes() { return notes; }
    public Instant getArchivedAt() { return archivedAt; }
    public StaffAccount getArchivedBy() { return archivedBy; }
    public StaffAccount getCreatedBy() { return createdBy; }
    public StaffAccount getUpdatedBy() { return updatedBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
