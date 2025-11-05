package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Getter
@Setter
public class ActividadAprovechamientoEspecieEntity {
    private Integer idActividadaprovechamientoEspecie; //[NU_ID_ACTIVIDADAPROVECHAMIENTO_ESPECIE] [int] IDENTITY(1,1) NOT NULL,
    private Integer idPlanManejo;//[NU_ID_PLAN_MANEJO] [int] NULL,
    private String codigoTipoActividadAprovechamiento;//[TX_CODIGO_TIPO_ACTIVIDAD_APROVECHAMIENTO] [varchar](20) NULL,
    private String codigoSubTipoActividadAprovedhamiento;//[TX_CODIGO_SUB_TIPO_ACTIVIDA_APROVECHAMIENTO] [varchar](20) NULL,
    private Integer idNombreCientifico;//[NU_ID_NOMBRE_CIENTIFICO] [INT] NULL,
    private Integer idNombreComun;//[NU_ID_NOMBRE_COMUN] [INT] NULL,
    private String nombreComun;
    private String nombreCientifico;
    private String familia;
    private BigDecimal dmc;
    private String codigoProductos;//[TX_CODIGO_PRODUCTOS] [VARCHAR](100) NULL,
    private String nombreProductos;//[TX_NOMBRE_PRODUCTOS] [VARCHAR](500) NULL,
    private String estado;//[TX_ESTADO] [char](1) NULL,
    private Integer idUsuarioRegistro;//[NU_ID_USUARIO_REGISTRO] [int] NULL,
    private Timestamp fechaRegistro;//[FE_FECHA_REGISTRO] [datetime] NULL,
    private Integer idUsuarioModificacion;//[NU_ID_USUARIO_MODIFICACION] [int] NULL,
    private Timestamp fechaModificacion;//[FE_FECHA_MODIFICACION] [datetime] NULL,
    private Integer idUsuarioElimina;//[NU_ID_USUARIO_ELIMINA] [int] NULL,
    private Timestamp fechaElimina;//[FE_FECHA_ELIMINA] [datetime] NULL,
}
