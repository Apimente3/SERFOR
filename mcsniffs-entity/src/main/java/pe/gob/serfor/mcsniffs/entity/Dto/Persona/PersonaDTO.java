package pe.gob.serfor.mcsniffs.entity.Dto.Persona;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
public class PersonaDTO {
    private Integer idPersona;//[NU_ID_PERSONA],
    private String nombres; //        [TX_NOMBRES],
    private String apellidoPaterno; //        [TX_APELLIDO_MATERNO],
    private String apellidoMaterno; //        [TX_APELLIDO_PATERNO],
    private String codigoTipopersona; //        [TX_CODIGO_TIPOPERSONA],
    private String codigoTipoDocumento; //        [TX_CODIGO_TIPO_DOCUMENTO],
    private String numeroDocumento; //        [TX_NUMERO_DOCUMENTO],
    private String ubigeoPersona; //        [TX_UBIGEO_PERSONA],
    private String direccion; //        [TX_DIRECCION],
    private String telefono; //        [TX_TELEFONO],
    private String email;//        [TX_EMAIL],
    private Integer idPersonaRepresentantelegal; //        [NU_ID_PERSONA_REPRESENTANTELEGAL],
   private String razonSocial; //         [TX_RAZON_SOCIAL],
   private Integer idPersonaSeguridad; //          [NU_ID_PERSONA_SEGURIDAD],
   private String estado; //         [TX_ESTADO]
   private Integer usuarioRegistro;
}
