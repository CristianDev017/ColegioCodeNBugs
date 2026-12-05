package colegio.dto;

import colegio.exception.DatosInvalidosException;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PeticionNota {

    private int idPonderacion;
    private List<RegistroNota> registros;

    public int getIdPonderacion() {
        return idPonderacion;
    }

    public List<RegistroNota> getRegistros() {
        return registros;
    }

    public void validar() throws DatosInvalidosException {

        if (idPonderacion <= 0) {
            throw new DatosInvalidosException("Selecciona la actividad");
        }

        if (registros == null || registros.isEmpty()) {
            throw new DatosInvalidosException("No hay notas para guardar");
        }

        if (registros.size() > 50) {
            throw new DatosInvalidosException("Maximo 50 estudiantes por envio");
        }

        Set<Integer> vistos = new HashSet<>();

        for (RegistroNota registro : registros) {

            if (registro == null || registro.getIdInscripcion() <= 0) {
                throw new DatosInvalidosException("Estudiante invalido");
            }

            if (!vistos.add(registro.getIdInscripcion())) {
                throw new DatosInvalidosException("Estudiante repetido en la lista");
            }

            BigDecimal valor = registro.getValor();

            if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
                throw new DatosInvalidosException("Todas las notas deben ser numeros desde 0");
            }

            if (valor.scale() > 2) {
                throw new DatosInvalidosException("Las notas admiten maximo 2 decimales");
            }
        }
    }
}