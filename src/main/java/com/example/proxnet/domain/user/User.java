package com.example.proxnet.domain.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    /**
     * Entidade `User` representa um usuário da aplicação.
     * Campos principais:
     * - id: chave primária gerada automaticamente
     * - name: nome do usuário (obrigatório)
     * - bio: biografia/descrição (até 1000 caracteres)
     * - stack: stack de tecnologias (ex: "Java, Spring, React")
     * - position: cargo/posição (ex: "Desenvolvedor")
     * - uuidBluetooth: UUID do dispositivo Bluetooth (mapeado para coluna uuid_bluetooth)
     * - firebaseUid: identificador único do Firebase (único no banco)
     */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String bio;

    private String stack;

    // cargo
    private String position;

    @Column(name = "uuid_bluetooth")
    private String uuidBluetooth;

    @Column(name = "firebase_uid", unique = true)
    private String firebaseUid;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    public User() {}

    public User(Long id, String name, String bio, String stack, String position, String uuidBluetooth) {
        this.id = id;
        this.name = name;
        this.bio = bio;
        this.stack = stack;
        this.position = position;
        this.uuidBluetooth = uuidBluetooth;
    }

    public String getFirebaseUid() {
        return firebaseUid;
    }

    public void setFirebaseUid(String firebaseUid) {
        this.firebaseUid = firebaseUid;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getStack() {
        return stack;
    }

    public void setStack(String stack) {
        this.stack = stack;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getUuidBluetooth() {
        return uuidBluetooth;
    }

    public void setUuidBluetooth(String uuidBluetooth) {
        this.uuidBluetooth = uuidBluetooth;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
}
