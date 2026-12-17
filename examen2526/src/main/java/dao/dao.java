package dao;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

public interface dao {

	
	//tabla de productos desctalogados
	void crearTablaProductoNoVentas()throws SQLException;
	
	void cargarProductos(String Archivo)throws SQLException, IOException;
	
	void productosToFichero(String Categoria, boolean texto) throws SQLException, IOException;

	void cargarProductosBin(String Archivo)throws SQLException, IOException, ClassNotFoundException;
	
	
}
