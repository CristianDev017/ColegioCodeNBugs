
package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PeticionEmpleado {

    private String nombres;
    private String apellidos;
    private String dpi;
    private String fechaNacimiento;
    private String telefono;
    private String direccion;
    private String puesto;
    private String fechaContratacion;
    private BigDecimal salario;

    private String username;
    private String correo;
    private String password;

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

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getPuesto() {
        return puesto;
    }

    public String getFechaContratacion() {
        return fechaContratacion;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public String getUsername() {
        return username;
    }

    public String getCorreo() {
        return correo;
    }

    public String getPassword() {
        return password;
    }

    public boolean tieneCuenta() {
        return (username != null && !username.isBlank())
                || (correo != null && !correo.isBlank())
                || (password != null && !password.isBlank());
    }

    public void validar() throws DatosInvalidosException {

        if (nombres == null || nombres.trim().isEmpty()) {
            throw new DatosInvalidosException("Los nombres son obligatorios");
        }

        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new DatosInvalidosException("Los apellidos son obligatorios");
        }

        if (dpi == null || !dpi.matches("[0-9]{13}")) {
            throw new DatosInvalidosException("El DPI debe tener 13 digitos");
        }

        if (puesto == null || puesto.trim().isEmpty()) {
            throw new DatosInvalidosException("Selecciona un puesto");
        }

        if (!puesto.equals("Maestro")
                && !puesto.equals("Secretaría")
                && !puesto.equals("Biblioteca")
                && !puesto.equals("Limpieza")
                && !puesto.equals("Mantenimiento")
                && !puesto.equals("Administrativo")) {
            throw new DatosInvalidosException("Puesto invalido");
        }

        try {
            LocalDate.parse(fechaNacimiento);
            LocalDate.parse(fechaContratacion);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new DatosInvalidosException("Las fechas son invalidas");
        }

        if (salario == null || salario.compareTo(BigDecimal.ZERO) < 0) {
            throw new DatosInvalidosException("El salario es invalido");
        }

        nombres = nombres.trim();
        apellidos = apellidos.trim();

        if (nombres.length() > 80 || apellidos.length() > 80) {
            throw new DatosInvalidosException("Nombre o apellido demasiado largo");
        }

        if (telefono != null && telefono.length() > 15) {
            throw new DatosInvalidosException("El telefono es demasiado largo");
        }

        if (direccion != null && direccion.length() > 200) {
            throw new DatosInvalidosException("La direccion es demasiado larga");
        }
    }

    public void validarCuenta() throws DatosInvalidosException {

        if (username == null || username.trim().isEmpty()) {
            throw new DatosInvalidosException("Ingresa un nombre de usuario");
        }

        if (correo == null || correo.trim().isEmpty()) {
            throw new DatosInvalidosException("Ingresa el correo del empleado");
        }

        if (password == null || password.isBlank()) {
            throw new DatosInvalidosException("Ingresa una contrasena");
        }

        username = username.trim();
        correo = correo.trim();

        if (username.length() > 50) {
            throw new DatosInvalidosException("El usuario es demasiado largo");
        }

        if (correo.length() > 100 || !correo.contains("@")) {
            throw new DatosInvalidosException("El correo no es valido");
        }
    }

    public void validarCuentaEdicion() throws DatosInvalidosException {
        if (username == null || username.trim().isEmpty()) {
            throw new DatosInvalidosException("Ingresa un nombre de usuario");
        }

        if (correo == null || correo.trim().isEmpty()) {
            throw new DatosInvalidosException("Ingresa el correo del empleado");
        }

        username = username.trim();
        correo = correo.trim();

        if (username.length() > 50) {
            throw new DatosInvalidosException("El usuario es demasiado largo");
        }

        if (correo.length() > 100 || !correo.contains("@")
                || correo.contains(" ")) {
            throw new DatosInvalidosException("El correo no es valido");
        }
    }
}
