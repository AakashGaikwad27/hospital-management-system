package com.healthmanagement.hospitalmanagement.entity;

import com.healthmanagement.hospitalmanagement.Enum.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name="invoice_items")
@Getter @Setter @NoArgsConstructor
public class InvoiceItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="invoice_id",nullable=false,updatable=false) private Invoice invoice;
 @Enumerated(EnumType.STRING) @Column(name="type",nullable=false,length=24) private InvoiceItemType type;
 @Column(name="description",nullable=false,length=200) private String description;
 @Column(name="quantity",nullable=false) private int quantity;
 @Column(name="unit_price",nullable=false,precision=14,scale=2) private BigDecimal unitPrice=BigDecimal.ZERO.setScale(2);
 @Column(name="amount",nullable=false,precision=14,scale=2) private BigDecimal amount=BigDecimal.ZERO.setScale(2);
}
