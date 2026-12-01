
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