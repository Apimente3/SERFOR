package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;

import org.locationtech.jts.geom.Geometry;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;

@Data
public class TipoBosqueEntity extends BaseEntity{
    private Integer id;
    private Short idTipoBosque;
    private String descripcion;
    private String region;
    private Double area;
    //private String geometria;
    //private String geometriaIntersectada;
    private GeometriaEntity geometria;
    private GeometriaEntity geometriaIntersectada; 
}

