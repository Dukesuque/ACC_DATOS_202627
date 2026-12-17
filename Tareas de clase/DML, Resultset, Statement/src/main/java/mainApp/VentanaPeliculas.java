package mainApp;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import utils.PeliculasUtils;

public class VentanaPeliculas extends JFrame {

	private static final long serialVersionUID = 1L;

	public VentanaPeliculas() {

		setTitle("Sakila");
		setSize(650, 600);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLayout(new BorderLayout(10, 10));

		String[] etiquetas = { "ID", "Title", "Description", "Year", "Language ID", "Rental duration",
				"Rental rate", "Length", "Replacement cost", "Rating" };

		JTextField[] campos = new JTextField[etiquetas.length];

		JPanel panelEtiquetas = new JPanel(new GridLayout(etiquetas.length, 1, 5, 5));
		JPanel panelCampos = new JPanel(new GridLayout(etiquetas.length, 1, 5, 5));

		for (int i = 0; i < etiquetas.length; i++) {
			campos[i] = new JTextField();
			panelEtiquetas.add(new JLabel(etiquetas[i]));
			panelCampos.add(campos[i]);
		}

		campos[0].setEditable(false);

		JPanel panelFormulario = new JPanel(new BorderLayout(15, 0));
		panelFormulario.setBorder(BorderFactory.createTitledBorder("Film"));
		panelFormulario.add(panelEtiquetas, BorderLayout.WEST);
		panelFormulario.add(panelCampos, BorderLayout.CENTER);

		DefaultTableModel modeloActores = new DefaultTableModel(new String[] { "ID", "First name", "Last name" }, 0);
		JTable tablaActores = new JTable(modeloActores);

		JScrollPane scrollActores = new JScrollPane(tablaActores);
		scrollActores.setBorder(BorderFactory.createTitledBorder("Actors"));

		JButton btnPrimero = new JButton("<<");
		JButton btnAnterior = new JButton("<");
		JButton btnSiguiente = new JButton(">");
		JButton btnUltimo = new JButton(">>");
		JButton btnNuevo = new JButton("NUEVO");
		JButton btnGuardar = new JButton("GUARDAR");

		btnPrimero.addActionListener(e -> PeliculasUtils.primero(campos, modeloActores));
		btnAnterior.addActionListener(e -> PeliculasUtils.anterior(campos, modeloActores));
		btnSiguiente.addActionListener(e -> PeliculasUtils.siguiente(campos, modeloActores));
		btnUltimo.addActionListener(e -> PeliculasUtils.ultimo(campos, modeloActores));
		btnNuevo.addActionListener(e -> PeliculasUtils.nuevo(campos, modeloActores));
		btnGuardar.addActionListener(e -> PeliculasUtils.guardar(campos, modeloActores));

		JPanel panelBotones = new JPanel();
		panelBotones.add(btnPrimero);
		panelBotones.add(btnAnterior);
		panelBotones.add(btnSiguiente);
		panelBotones.add(btnUltimo);
		panelBotones.add(btnNuevo);
		panelBotones.add(btnGuardar);

		add(panelFormulario, BorderLayout.NORTH);
		add(scrollActores, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);

		PeliculasUtils.cargarPeliculas(campos, modeloActores);
	}
}