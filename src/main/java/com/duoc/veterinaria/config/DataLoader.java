package com.duoc.veterinaria.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.duoc.veterinaria.model.Mascota;
import com.duoc.veterinaria.model.Usuario;
import com.duoc.veterinaria.repository.MascotaRepository;
import com.duoc.veterinaria.repository.UsuarioRepository;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initUsuarios(UsuarioRepository usuarioRepository,
                                   MascotaRepository mascotaRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            if (usuarioRepository.count() == 0) {
                usuarioRepository.save(new Usuario(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        "ADMIN",
                        "Administrador",
                        "admin@veterinaria.com"));

                usuarioRepository.save(new Usuario(
                        "veterinario",
                        passwordEncoder.encode("vet123"),
                        "VETERINARIO",
                        "Dr. Juan Pérez",
                        "juan@veterinaria.com"));

                usuarioRepository.save(new Usuario(
                        "recepcion",
                        passwordEncoder.encode("recep123"),
                        "RECEPCION",
                        "María González",
                        "maria@veterinaria.com"));
            }

            if (mascotaRepository.count() == 0) {
                mascotaRepository.save(new Mascota(
                        "Luna",
                        "Perro",
                        "Mestiza",
                        3,
                        "Hembra",
                        "Santiago Centro",
                        "DISPONIBLE",
                        "https://placehold.co/600x400?text=Luna"));

                mascotaRepository.save(new Mascota(
                        "Milo",
                        "Gato",
                        "Siames",
                        2,
                        "Macho",
                        "Providencia",
                        "DISPONIBLE",
                        "https://placehold.co/600x400?text=Milo"));

                mascotaRepository.save(new Mascota(
                        "Nina",
                        "Perro",
                        "Poodle",
                        4,
                        "Hembra",
                        "La Florida",
                        "ADOPTADA",
                        "https://placehold.co/600x400?text=Nina"));

                mascotaRepository.save(new Mascota(
                        "Toby",
                        "Perro",
                        "Beagle",
                        1,
                        "Macho",
                        "Maipu",
                        "DISPONIBLE",
                        "https://placehold.co/600x400?text=Toby"));
            }
        };
    }
}
