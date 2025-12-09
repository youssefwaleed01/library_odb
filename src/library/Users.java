package library;

import javax.persistence.*;

@Entity
public class Users {

    @Id @GeneratedValue
    private Long id;

    private String name;
    private String email;

    public Users() {}

    public Users(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
