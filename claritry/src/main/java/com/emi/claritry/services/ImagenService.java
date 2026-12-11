package com.emi.claritry.services;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service 
public class ImagenService {

    public static final String CARPETA = "uploads";
    private static final long MAX_BYTES = 1024 * 1024;
    private static final List<String> TIPOS = List.of("image/jpeg", "image/png");

    public String validar(MultipartFile archivo){
        if(archivo == null || archivo.isEmpty()){
            return null;
        }
        if(!TIPOS.contains(archivo.getContentType())){
            return "La imagen debe estar en formato JPG o PNG";
        }
        if(archivo.getSize() > MAX_BYTES){
            return "La imagen pesa más de 1MB";
        }
        return null;
    }

    public String guardar(MultipartFile archivo){
        String error = validar(archivo);
        if(error != null){
            throw new IllegalArgumentException(error);
        }
        String extension = "image/png".equals(archivo.getContentType()) ? ".png" : ".jpg";
        String nombre = UUID.randomUUID() + extension;
        try{
            Path carpeta = Paths.get(CARPETA).toAbsolutePath();
            Files.createDirectories(carpeta);
            archivo.transferTo(carpeta.resolve(nombre));
        } catch (IOException e){
            throw new UncheckedIOException("Fue imposible guardar la imagen", e);
        }
        return "/" + CARPETA + "/" + nombre;
    }
}
