package pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral;

 
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "data", 
        "message",        
        "success"
}) 
public class EspecieForestalDto {


    @JsonProperty("data")
    private List<Data> data;
  
   
    @JsonProperty("message")
    private String message;
   
    @JsonProperty("success")
    private boolean success;
   
    @JsonProperty("codigo")
    private String codigo;
 
     
    public static class Data{

        short idEspecie ;
        String codfor ;
        String nombreCientifico ;
        String nombreComun ;
        String autor ;
        String sinonimia ;
        String familia ;
        Integer numero_lista ;
        String fuente;
        String categoria ;
        String oficial ;
        String habitoCrecimiento ;
        String tipouso ;
        String cites;
        String nombrecomercial;
        Integer dmc ;
        Integer idFuenteOficial;

        short idNombreComun;
        String especie;
        String esMaderable;

        String idsEspecie;

        Boolean isCite;
	 

        
        public Data() {
        }

        public Boolean getIsCite() {
            return isCite;
        }
        public void setIsCite(Boolean isCite) {
            this.isCite = isCite;
        }

        public String getIdsEspecie() {
            return idsEspecie;
        }
        public void setIdsEspecie(String idsEspecie) {
            this.idsEspecie = idsEspecie;
        }
        public short getIdEspecie() {
            return idEspecie;
        }
        public void setIdEspecie(short idEspecie) {
            this.idEspecie = idEspecie;
        }
        public String getCodfor() {
            return codfor;
        }
        public void setCodfor(String codfor) {
            this.codfor = codfor;
        }
        public String getNombreCientifico() {
            return nombreCientifico;
        }
        public void setNombreCientifico(String nombreCientifico) {
            this.nombreCientifico = nombreCientifico;
        }
        public String getNombreComun() {
            return nombreComun;
        }
        public void setNombreComun(String nombreComun) {
            this.nombreComun = nombreComun;
        }
        public String getAutor() {
            return autor;
        }
        public void setAutor(String autor) {
            this.autor = autor;
        }
        public String getSinonimia() {
            return sinonimia;
        }
        public void setSinonimia(String sinonimia) {
            this.sinonimia = sinonimia;
        }
        public String getFamilia() {
            return familia;
        }
        public void setFamilia(String familia) {
            this.familia = familia;
        }
        public Integer getNumero_lista() {
            return numero_lista;
        }
        public void setNumero_lista(Integer numero_lista) {
            this.numero_lista = numero_lista;
        }
        public String getFuente() {
            return fuente;
        }
        public void setFuente(String fuente) {
            this.fuente = fuente;
        }
        public String getCategoria() {
            return categoria;
        }
        public void setCategoria(String categoria) {
            this.categoria = categoria;
        }
        public String getOficial() {
            return oficial;
        }
        public void setOficial(String oficial) {
            this.oficial = oficial;
        }
        public String getHabitoCrecimiento() {
            return habitoCrecimiento;
        }
        public void setHabitoCrecimiento(String habitoCrecimiento) {
            this.habitoCrecimiento = habitoCrecimiento;
        }
        public String getTipouso() {
            return tipouso;
        }
        public void setTipouso(String tipouso) {
            this.tipouso = tipouso;
        }
        public String getCites() {
            return cites;
        }
        public void setCites(String cites) {
            this.cites = cites;
        }
        public String getNombrecomercial() {
            return nombrecomercial;
        }
        public void setNombrecomercial(String nombrecomercial) {
            this.nombrecomercial = nombrecomercial;
        }
        public Integer getDmc() {
            return dmc;
        }
        public void setDmc(Integer dmc) {
            this.dmc = dmc;
        }
        public Integer getIdFuenteOficial() {
            return idFuenteOficial;
        }
        public void setIdFuenteOficial(Integer idFuenteOficial) {
            this.idFuenteOficial = idFuenteOficial;
        }


    }

     public String getCodigo() {
        return codigo;
    }




    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }


    public String getMessage() {
        return message;
    }




    public void setMessage(String message) {
        this.message = message;
    }




    public boolean isSuccess() {
        return success;
    }




    public void setSuccess(boolean success) {
        this.success = success;
    }




    public List<Data> getData() {
        return data;
    }




    public void setData(List<Data> data) {
        this.data = data;
    }


    
   
}