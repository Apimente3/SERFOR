package pe.gob.serfor.mcsniffs.entity;

import lombok.Data;

@Data
public class DMLEntity {
	Integer id;
	int[] ids;
	Integer rowsAffected;
	Boolean success;
	Error error;
	public DMLEntity() {
		this.success=true;
		this.error = new Error();
	}
	@Data
	public static class Error{
		Integer number;
		String severity;
		String state;
		String procedure;
		Integer line;
		String message;
	}
}
