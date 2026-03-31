package com.duoc.veterinaria.security;

public class JwtConstants {
    public static final String SECRET = "mi_clave_super_secreta_para_jwt_2026_veterinaria_segura";
    public static final long EXPIRATION = 86400000;
    public static final String PREFIX = "Bearer ";
    public static final String HEADER = "Authorization";
}