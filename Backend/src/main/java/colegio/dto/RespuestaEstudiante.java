package colegio.dto;

import colegio.model.EncargadoEstudiante;
import colegio.model.Estudiante;
import colegio.model.FichaMedica;

import java.util.List;

public class RespuestaEstudiante {

    private Estudiante estudiante;
    private FichaMedica ficha;
    private List<EncargadoEstudiante> encargados;

    public RespuestaEstudiante(Estudiante estudiante, FichaMedica ficha,
                               List<EncargadoEstudiante> encargados) {
        this.estudiante = estudiante;
        this.ficha = ficha;
        this.encargados = encargados;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public FichaMedica getFicha() {
        return ficha;
    }

    public List<EncargadoEstudiante> getEncargados() {
        return encargados;
    }
}