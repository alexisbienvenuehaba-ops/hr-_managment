package com.example.rh_managment.entity;

import com.example.rh_managment.enums.ServiceStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import lombok.EqualsAndHashCode;




@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "service")
public class ServiceEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_service")
    private Long idService;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_department", nullable = false)
    private DepartmentEntity department;

    @Column(name = "name_service", nullable = false, unique = true)
    private String nameService;

    @Column(name = "description_service")
    private String descriptionService;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_service", nullable = false)
    private ServiceStatus statusService = ServiceStatus.ACTIVE;

}