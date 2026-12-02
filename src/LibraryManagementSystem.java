
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;



public class LibraryManagementSystem extends JFrame {

    private Library library;

    private JTable bookTable, memberTable, loanTable;
    private DefaultTableModel bookModel, memberModel, loanModel;

    public LibraryManagementSystem() {

        library = Library.loadData();

        setTitle("Library Management System");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createGUI();
        refreshTables();
    }
    private void createGUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());

        JLabel heading = new JLabel(
                "LIBRARY MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);
        heading.setOpaque(true);
        heading.setBackground(new Color(42, 62, 85));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        mainPanel.add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();