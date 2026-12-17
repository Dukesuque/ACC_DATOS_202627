package Tarea1;
import java.io.Serializable;

public class Empleado implements Serializable {

	
	private static final long serialVersionUID = 1L;
	String Empresa;
	int edad;
	int num_empleados;
	
	
	public Empleado(String empresa, int edad, int num_empleados) {
		super();
		Empresa = empresa;
		this.edad = edad;
		this.num_empleados = num_empleados;
	}
	

	public String getEmpresa() {
		return Empresa;
	}
	public void setEmpresa(String empresa) {
		Empresa = empresa;
	}
	public int getEdad() {
		return edad;
	}
	public void setEdad(int edad) {
		this.edad = edad;
	}
	public int getNum_empleados() {
		return num_empleados;
	}
	public void setNum_empleados(int num_empleados) {
		this.num_empleados = num_empleados;
	}


	@Override
	public String toString() {
		return "Empleado [Empresa=" + Empresa + ", edad=" + edad + ", num_empleados=" + num_empleados + "]";
	}
	
	
	
	
	
	
}
