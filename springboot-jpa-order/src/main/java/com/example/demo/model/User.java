package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "`user`")
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(comment = "使用者編號")
	private Integer id;
	
	@Column(comment = "登入帳號", nullable = false, unique = true, length = 50)
	private String username;
	
	@Column(comment = "密碼雜湊值", nullable = false, length = 255)
	private String password;
	
	@Column(comment = "角色: USER 或 ADMIN", nullable = false, length = 20)
	private String role = "USER";
	
	@Column(comment = "帳號是否啟用", nullable = false)
	private Boolean enabled = true;
}
