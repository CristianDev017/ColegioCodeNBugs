package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PeticionEstudiante {

    private String nombres;
    private String apellidos;
    private String dpi;
    private String fechaNacimiento;
    private String genero;
    private String direccion;

    private String correo;

    private String alergias;
    private String condiciones;
    private String contactoEmergencia;
    private String telefonoEmergencia;

    private PeticionEncargado encargado;

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getDpi() {
        return dpi;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getGenero() {
        return genero;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCorreo() {
        return correo;
    }

    public String getAlergias() {
        return alergias;
    }

    public String getCondiciones() {
        return condiciones;
    }

    public String getContactoEmergencia() {
        return contactoEmergencia;
    }

    public String getTelefonoEmergencia() {
        return telefonoEmergencia;
    }

    public PeticionEncargado getEncargado() {
        return encargado;
    }

    public void validar() throws DatosInvalidosException {

        if (nombres == null || nombres.trim().isEmpty()) {
            throw new DatosInvalidosException("Los nombres son obligatorios");
        }

        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new DatosInvalidosException("Los apellidos son obligatorios");
        }

        nombres = nombres.trim();
        apellidos = apellidos.trim();

        if (nombres.length() > 80 || apellidos.length() > 80) {
            throw new DatosInvalidosException("Nombre o apellido demasiado largo");
        }

        if (dpi == null || dpi.trim().isEmpty()) {
            dpi = null;
        } else {
            dpi = dpi.trim();

            if (!dpi.matches("[0-9]{13}")) {
                throw new DatosInvalidosException("El DPI debe tener 13 digitos");
            }
        }

        try {
            LocalDate nacimiento = LocalDate.parse(fechaNacimiento);

            if (nacimiento.isAfter(LocalDate.now())) {
                throw new DatosInvalidosException("La fecha de nacimiento no puede ser futura");
            }
        } catch (DateTimeParseException | NullPointerException e) {
            throw new DatosInvalidosException("La fecha de nacimiento es invalida");
        }

        if (genero == null || (!genero.equals("M") && !genero.equals("F"))) {
            throw new DatosInvalidosException("Selecciona el genero");
        }

        direccion = limpiarOpcional(direccion);

        if (direccion != null && direccion.length() > 200) {
            throw new DatosInvalidosException("La direccion es demasiado larga");
        }

        alergias = limpiarOpcional(alergias);
        condiciones = limpiarOpcional(condiciones);

        if (contactoEmergencia == null || contactoEmergencia.trim().isEmpty()) {
            throw new DatosInvalidosException("El contacto de emergencia es obligatorio");
        }

        if (telefonoEmergencia == null || telefonoEmergencia.trim().isEmpty()) {
            throw new DatosInvalidosException("El telefono de emergencia es obligatorio");
        }

        contactoEmergencia = contactoEmergencia.trim();
        telefonoEmergencia = telefonoEmergencia.trim();

        if (contactoEmergencia.length() > 100) {
            throw new DatosInvalidosException("El contacto de emergencia es demasiado largo");
        }

        if (telefonoEmergencia.length() > 15) {
            throw new DatosInvalidosException("El telefono de emergencia es demasiado largo");
        }
    }

    public void validarCuenta() throws DatosInvalidosException {

        if (correo == null || correo.trim().isEmpty()) {
            throw new DatosInvalidosException("Ingresa el correo del estudiante");
        }

        correo = correo.trim();

        if (correo.length() > 100 || !correo.contains("@")) {
            throw new DatosInvalidosException("El correo no es valido");
        }
    }

    public void validarEncargado() throws DatosInvalidosException {

        if (encargado == null) {
            throw new DatosInvalidosException("Ingresa los datos del encargado");
        }

        encargado.validar();
    }

    private String limpiarOpcional(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        return texto.trim();
    }
}