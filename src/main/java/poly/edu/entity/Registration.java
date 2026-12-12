package poly.edu.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "Registrations")
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @NotBlank(message = "Vui lòng nhập tên sinh viên.")
    @Size(max = 100, message = "Tên sinh viên tối đa 100 ký tự.")
    @Column(name = "StudentName", nullable = false, length = 100)
    private String studentName;

    @NotBlank(message = "Vui lòng nhập email.")
    @Email(message = "Email không đúng định dạng.")
    @Size(max = 100, message = "Email tối đa 100 ký tự.")
    @Column(name = "Email", nullable = false, length = 100)
    private String email;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự.")
    @Column(name = "Phone", length = 20)
    private String phone;

    @NotNull(message = "Vui lòng chọn ngày đăng ký.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "RegisterDate", nullable = false)
    private LocalDate registerDate;

    @Column(name = "Paid", nullable = false)
    private Boolean paid = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "WorkshopId", nullable = false)
    private Workshop workshop;

    public Registration() {
    }

    @PrePersist
    public void beforeInsert() {
        normalizeFields();
        if (registerDate == null) {
            registerDate = LocalDate.now();
        }
        if (paid == null) {
            paid = false;
        }
    }

    @PreUpdate
    public void beforeUpdate() {
        normalizeFields();
        if (paid == null) {
            paid = false;
        }
    }

    private void normalizeFields() {
        if (studentName != null) {
            studentName = studentName.trim();
        }
        if (email != null) {
            email = email.trim();
        }
        if (phone != null) {
            phone = phone.trim();
            if (phone.isEmpty()) {
                phone = null;
            }
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(LocalDate registerDate) {
        this.registerDate = registerDate;
    }

    public Boolean getPaid() {
        return paid;
    }

    public void setPaid(Boolean paid) {
        this.paid = paid;
    }

    public Workshop getWorkshop() {
        return workshop;
    }

    public void setWorkshop(Workshop workshop) {
        this.workshop = workshop;
    }
}
