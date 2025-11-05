package pe.gob.serfor.mcsniffs.entity.Dto.GeoForestal;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.locationtech.jts.geom.Geometry;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.util.spatial.GeoJson.GeometrySerializer;

@Data
public class TituloHabilitanteDto {
    private Integer tipoProcesoTH;
    private String categoriaTH;
    private Integer idBloque;
    private Integer pubObjectid;
    private Integer prodObjectid;
    private String fuente;
    private String docreg;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "America/Lima")
    private Date fecreg;
    private String observ;
    private Integer zona;
    private Integer origen;
    private Integer tipcon;
    private String contra;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "America/Lima")
    private Date fecont;
    private Integer adenda;
    private String numreg;
    private String nomtit;
    private String nomrel;
    private String numruc;
    private Integer tipdoc;
    private String nrodoc;
    private String especi;
    private Integer concur;
    private Integer procot;
    private Double supsig;
    private Double supapr;
    private Double perime;
    private Double volapr;
    private String cuenca;
    private String sector;
    private String nomdis;
    private String nompro;
    private String nomdep;
    private String autfor;
    private Integer produc;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", timezone = "America/Lima")
    private Date fecini; 
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy", timezone = "America/Lima")
    private Date fecter; 
    private String docleg;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "America/Lima")
    private Date fecleg;
    private Integer cerfor;
    private Integer finali;
    private Integer situac;
    private String resosi;
    private String resaut;
    private Integer estmod;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "America/Lima")
    private Date fecmod;
    private Double supsus;
    private String ressus;
    private Integer estcon;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "America/Lima")
    private Date feccon;
    private Integer estosi;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss", timezone = "America/Lima")
    private Date fecosi;
    private Integer estade;
    private Integer objcon;
    private Integer aderef;
    private Integer nrotur;
    private Double pagoda;
    private Integer tipago;
    private String nropar;
    private String anotor;
    private String detalleBloque;
    private GeometriaBloque geometriaBloque;

    @Data
    public static class GeometriaBloque {
        private Integer idServicioWeb;
        private String ubigeo;
        private Integer tipoProcesoTH;
        private Double superficieAprobada;
        private Integer zona;
        @JsonSerialize(using = GeometrySerializer.class)
        Geometry geometria;
    }
}
