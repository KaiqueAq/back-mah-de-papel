package senai.mah.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(name = "uk_usuario_username", columnNames = "username"))
public class User {
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(nullable = false, length = 80, unique = true)
	private String username;
	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;
	@Column(nullable = false, length = 30)
	private String role;

	protected User() {}
	public User(String username, String passwordHash, String role) {
		this.username = username; this.passwordHash = passwordHash; this.role = role;
	}
	public Long getId() { return id; }
	public String getUsername() { return username; }
	public String getPasswordHash() { return passwordHash; }
	public String getRole() { return role; }
}
