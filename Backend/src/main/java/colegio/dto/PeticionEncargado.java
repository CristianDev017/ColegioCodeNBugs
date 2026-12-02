package colegio.dto;

import colegio.exception.DatosInvalidosException;

public class PeticionEncargado {

    private String nombres;
    private String apellidos;
    private String dpi;
    private String telefono;
    private String correo;
    private String direccion;
    private String parentesco;

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getDpi() {
        return dpi;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getParentesco() {
        return parentesco;
    }

    public void validar() throws DatosInvalidosException {

        if (nombres == null || nombres.trim().isEmpty()) {
            throw new DatosInvalidosException("Los nombres del encargado son obligatorios");
        }

        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new DatosInvalidosException("Los apellidos del encargado son obligatorios");
        }

        if (dpi == null || !dpi.trim().matches("[0-9]{13}")) {
            throw new DatosInvalidosException("El DPI del encargado debe tener 13 digitos");
        }

        if (telefono == null || telefono.trim().isEmpty()) {
            throw new DatosInvalidosException("El telefono del encargado es obligatorio");
        }

        if (parentesco == null || parentesco.trim().isEmpty()) {
            throw new DatosInvalidosException("El parentesco es obligatorio");
        }

        nombres = nombres.trim();
        apellidos = apellidos.trim();
        dpi = dpi.trim();
        telefono = telefono.trim();
        parentesco = parentesco.trim();

        if (nombres.length() > 80 || apellidos.length() > 80) {
            throw new DatosInvalidosException("Nombre o apellido del encargado demasiado largo");
        }

        if (telefono.length() > 15) {
            throw new DatosInvalidosException("El telefono del encargado es demasiado largo");
        }

        if (parentesco.length() > 30) {
            throw new DatosInvalidosException("El parentesco es demasiado largo");
        }

        if (correo == null || correo.trim().isEmpty()) {
            correo = null;
        } else {
            correo = correo.trim();

            if (correo.length() > 100 || !correo.contains("@")) {
                throw new DatosInvalidosException("El correo del encargado no es valido");
            }
        }

        if (direccion == null || direccion.trim().isEmpty()) {
            direccion = null;
        } else {
            direccion = direccion.trim();

            if (direccion.length() > 200) {
                throw new DatosInvalidosException("La direccion del encargado es demasiado larga");
            }
        }
    }
}