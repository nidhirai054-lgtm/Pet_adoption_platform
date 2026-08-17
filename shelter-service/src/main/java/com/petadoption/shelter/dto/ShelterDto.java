package com.petadoption.shelter.dto;

import com.petadoption.shelter.model.Shelter;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class ShelterDto {

    public static class Request {
        @NotBlank private String name;
        @NotBlank private String address;
        @NotBlank private String city;
        @NotBlank private String phone;
        @Email @NotBlank private String email;
        private String description;
        private Shelter.ShelterStatus status;
        
        public Request() {}
        public Request(String name, String address, String city, String phone, String email, String description, Shelter.ShelterStatus status) {
            this.name = name; this.address = address; this.city = city; this.phone = phone;
            this.email = email; this.description = description; this.status = status;
        }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Shelter.ShelterStatus getStatus() { return status; }
        public void setStatus(Shelter.ShelterStatus status) { this.status = status; }
        
        public static RequestBuilder builder() { return new RequestBuilder(); }
        public static class RequestBuilder {
            private String name, address, city, phone, email, description; private Shelter.ShelterStatus status;
            public RequestBuilder name(String name) { this.name = name; return this; }
            public RequestBuilder address(String address) { this.address = address; return this; }
            public RequestBuilder city(String city) { this.city = city; return this; }
            public RequestBuilder phone(String phone) { this.phone = phone; return this; }
            public RequestBuilder email(String email) { this.email = email; return this; }
            public RequestBuilder description(String description) { this.description = description; return this; }
            public RequestBuilder status(Shelter.ShelterStatus status) { this.status = status; return this; }
            public Request build() { return new Request(name, address, city, phone, email, description, status); }
        }
    }

    public static class Response {
        private Long id; private String name, address, city, phone, email, description; private Shelter.ShelterStatus status;
        
        public Response() {}
        public Response(Long id, String name, String address, String city, String phone, String email, String description, Shelter.ShelterStatus status) {
            this.id = id; this.name = name; this.address = address; this.city = city;
            this.phone = phone; this.email = email; this.description = description; this.status = status;
        }
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Shelter.ShelterStatus getStatus() { return status; }
        public void setStatus(Shelter.ShelterStatus status) { this.status = status; }
        
        public static ResponseBuilder builder() { return new ResponseBuilder(); }
        public static class ResponseBuilder {
            private Long id; private String name, address, city, phone, email, description; private Shelter.ShelterStatus status;
            public ResponseBuilder id(Long id) { this.id = id; return this; }
            public ResponseBuilder name(String name) { this.name = name; return this; }
            public ResponseBuilder address(String address) { this.address = address; return this; }
            public ResponseBuilder city(String city) { this.city = city; return this; }
            public ResponseBuilder phone(String phone) { this.phone = phone; return this; }
            public ResponseBuilder email(String email) { this.email = email; return this; }
            public ResponseBuilder description(String description) { this.description = description; return this; }
            public ResponseBuilder status(Shelter.ShelterStatus status) { this.status = status; return this; }
            public Response build() { return new Response(id, name, address, city, phone, email, description, status); }
        }
    }
}
