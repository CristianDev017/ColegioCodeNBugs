package colegio.dto;

import colegio.exception.DatosInvalidosException;

public class PeticionLibro {

    private String titulo;
    private String autor;
    private String editorial;
    private int cantidadTotal;

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getEditorial() {
        return editorial;
    }

    public int getCantidadTotal() {
        return cantidadTotal;
    }

    public void validar() throws DatosInvalidosException {

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new DatosInvalidosException("El titulo es obligatorio");
        }

        if (autor == null || autor.trim().isEmpty()) {
            throw new DatosInvalidosException("El autor es obligatorio");
        }

        if (editorial == null || editorial.trim().isEmpty()) {
            throw new DatosInvalidosException("La editorial es obligatoria");
        }

        titulo = titulo.trim();
        autor = autor.trim();
        editorial = editorial.trim();

        if (titulo.length() > 150) {
            throw new DatosInvalidosException("El titulo no puede pasar de 150 caracteres");
        }

        if (autor.length() > 100) {
            throw new DatosInvalidosException("El autor no puede pasar de 100 caracteres");
        }

        if (editorial.length() > 100) {
            throw new DatosInvalidosException("La editorial no puede pasar de 100 caracteres");
        }

        if (cantidadTotal < 1 || cantidadTotal > 9999) {
            throw new DatosInvalidosException("La cantidad debe estar entre 1 y 9999");
        }
    }
}