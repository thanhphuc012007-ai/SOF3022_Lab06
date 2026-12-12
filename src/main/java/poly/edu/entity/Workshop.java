package poly.edu.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Workshops")
public class Workshop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @NotBlank(message = "Vui lòng nhập tiêu đề workshop.")
    @Size(max = 150, message = "Tiêu đề tối đa 150 ký tự.")
    @Column(name = "Title", nullable = false, length = 150)
    private String title;

    @NotBlank(message = "Vui lòng nhập chủ đề.")
    @Size(max = 100, message = "Chủ đề tối đa 100 ký tự.")
    @Column(name = "Topic", nullable = false, length = 100)
    private String topic;

    @NotNull(message = "Vui lòng nhập học phí.")
    @DecimalMin(value = "0.0", message = "Học phí phải lớn hơn hoặc bằng 0.")
    @Column(name = "Fee", nullable = false)
    private Double fee;

    @NotNull(message = "Vui lòng chọn ngày tổ chức.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "StartDate", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "Vui lòng nhập số lượng chỗ.")
    @Min(value = 1, message = "Số lượng chỗ phải từ 1 trở lên.")
    @Column(name = "Capacity", nullable = false)
    private Integer capacity;

    @Column(name = "Active", nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "workshop", fetch = FetchType.LAZY)
    private List<Registration> registrations = new ArrayList<>();

    public Workshop() {
    }

    @PrePersist
    @PreUpdate
    public void normalizeFields() {
        if (title != null) {
            title = title.trim();
        }
        if (topic != null) {
            topic = topic.trim();
        }
        if (active == null) {
            active = true;
        }
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Double getFee() {
        return fee;
    }

    public void setFee(Double fee) {
        this.fee = fee;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<Registration> getRegistrations() {
        return registrations;
    }

    public void setRegistrations(List<Registration> registrations) {
        this.registrations = registrations;
    }
}
