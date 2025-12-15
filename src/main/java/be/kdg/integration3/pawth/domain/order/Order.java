package be.kdg.integration3.pawth.domain.order;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "vw_orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 128)
    private String fullName;

    @Column(nullable = false, length = 64)
    private String email;

    @Column(name = "address_line", nullable = false, length = 256)
    private String addressLine;

    @Column(nullable = false, length = 64)
    private String city;

    @Column(name = "postal_code", nullable = false, length = 16)
    private String postalCode;

    @Column(nullable = false, length = 64)
    private String country;

    @Column(name = "user_id")
    private Long userId;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "is_paid", nullable = false)
    private boolean isPaid;

    @Column(name = "accept_terms", nullable = false)
    private boolean acceptTerms;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
