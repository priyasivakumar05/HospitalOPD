package com.hospital.model;

/**
 * Patient - Model class for patient data
 */
public class Patient {

    private int id;
    private String fullName;
    private String username;
    private String email;
    private String phone;
    private int age;
    private String gender;
    private String address;
    private String password;

    public Patient() {}

    public Patient(String fullName, String username, String email,
                   String phone, int age, String gender, String address, String password) {
        this.fullName = fullName;
        this.username = username;
        this.email    = email;
        this.phone    = phone;
        this.age      = age;
        this.gender   = gender;
        this.address  = address;
        this.password = password;
    }

    // Getters and Setters
    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public String getFullName()             { return fullName; }
    public void setFullName(String n)       { this.fullName = n; }
    public String getUsername()             { return username; }
    public void setUsername(String u)       { this.username = u; }
    public String getEmail()                { return email; }
    public void setEmail(String e)          { this.email = e; }
    public String getPhone()                { return phone; }
    public void setPhone(String p)          { this.phone = p; }
    public int getAge()                     { return age; }
    public void setAge(int a)               { this.age = a; }
    public String getGender()               { return gender; }
    public void setGender(String g)         { this.gender = g; }
    public String getAddress()              { return address; }
    public void setAddress(String a)        { this.address = a; }
    public String getPassword()             { return password; }
    public void setPassword(String p)       { this.password = p; }

    @Override
    public String toString() {
        return "Patient{id=" + id + ", name=" + fullName + ", email=" + email + "}";
    }
}
