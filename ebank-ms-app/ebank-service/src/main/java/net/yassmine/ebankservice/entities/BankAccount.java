package net.yassmine.ebankservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.*;
import net.yassmine.ebankservice.model.Customer;

import java.util.Date;

@Entity
@Getter@Setter@NoArgsConstructor@AllArgsConstructor@Builder

public class BankAccount {
    @Id
    private String id;
    private Date creatAt;
    private double balance;
    private String type;
    private long customerId;
    @Transient
    private Customer customer;

}
