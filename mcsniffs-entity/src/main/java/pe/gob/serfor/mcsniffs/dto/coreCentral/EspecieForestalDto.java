package pe.gob.serfor.mcsniffs.dto.coreCentral;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EspecieForestalDto {
    String especie;
    String nombreCientifico;
    Integer idEspecie;
    String nombreComun;
    Integer idNombreComun;
    String familia;
    Integer dmc;
    String nombrecomercial;
    String nombreGeneradoExtension;
}
