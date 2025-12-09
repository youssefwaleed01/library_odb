package library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.persistence.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class LibraryGUI extends JFrame {

    private EntityManagerFactory emf;
    private EntityManager em;

    private JTable userTable;
    private JTable bookTable;
    private JTable loanTable;

    private DefaultTableModel userModel;
    private DefaultTableModel bookModel;
    private DefaultTableModel loanModel;

    public LibraryGUI() {
        setTitle("Library System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // إنشاء EntityManager
        emf = Persistence.createEntityManagerFactory("library");
        em = emf.createEntityManager();

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Users", createUserPanel());
        tabs.add("Books", createBookPanel());
        tabs.add("Loans", createLoanPanel());

        add(tabs);
        loadData();
    }

    // ----- Users Panel -----
    private JPanel createUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        userModel = new DefaultTableModel(new Object[]{"ID", "Name", "Email"}, 0);
        userTable = new JTable(userModel);
        panel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel form = new JPanel();
        JTextField nameField = new JTextField(10);
        JTextField emailField = new JTextField(10);
        JButton addButton = new JButton("Add User");

        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(addButton);

        addButton.addActionListener(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            if (!name.isEmpty() && !email.isEmpty()) {
                em.getTransaction().begin();
                Users user = new Users(name, email);
                em.persist(user);
                em.getTransaction().commit();
                userModel.addRow(new Object[]{user.getId(), user.getName(), user.getEmail()});
                nameField.setText("");
                emailField.setText("");
            }
        });

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // ----- Books Panel -----
    private JPanel createBookPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        bookModel = new DefaultTableModel(new Object[]{"ID", "Title", "Author", "Available"}, 0);
        bookTable = new JTable(bookModel);
        panel.add(new JScrollPane(bookTable), BorderLayout.CENTER);

        JPanel form = new JPanel();
        JTextField titleField = new JTextField(10);
        JTextField authorField = new JTextField(10);
        JButton addButton = new JButton("Add Book");

        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Author:"));
        form.add(authorField);
        form.add(addButton);

        addButton.addActionListener(e -> {
            String title = titleField.getText();
            String author = authorField.getText();
            if (!title.isEmpty() && !author.isEmpty()) {
                em.getTransaction().begin();
                Book book = new Book(title, author);
                em.persist(book);
                em.getTransaction().commit();
                bookModel.addRow(new Object[]{book.getId(), book.getTitle(), book.getAuthor(), book.isAvailable()});
                titleField.setText("");
                authorField.setText("");
            }
        });

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // ----- Loans Panel -----
    private JPanel createLoanPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        loanModel = new DefaultTableModel(new Object[]{"ID", "User", "Book", "Loan Date", "Due Date", "Returned"}, 0);
loanTable = new JTable(loanModel);
        panel.add(new JScrollPane(loanTable), BorderLayout.CENTER);

        JPanel form = new JPanel();
        JComboBox<Users> userCombo = new JComboBox<>();
        JComboBox<Book> bookCombo = new JComboBox<>();
        JButton addButton = new JButton("Add Loan");

        form.add(new JLabel("User:"));
        form.add(userCombo);
        form.add(new JLabel("Book:"));
        form.add(bookCombo);
        form.add(addButton);

        addButton.addActionListener(e -> {
            Users user = (Users) userCombo.getSelectedItem();
            Book book = (Book) bookCombo.getSelectedItem();
            if (user != null && book != null && book.isAvailable()) {
                em.getTransaction().begin();
                Loan loan = new Loan(user, book, LocalDate.now(), LocalDate.now().plusDays(14));
                book.setAvailable(false);
                em.persist(loan);
                em.getTransaction().commit();
                loanModel.addRow(new Object[]{loan.getId(), user.getName(), book.getTitle(), loan.getLoanDate(), loan.getDueDate(), loan.isReturned()});
                loadData(); // تحديث القوائم
            }
        });

        panel.add(form, BorderLayout.SOUTH);

        // تحميل المستخدمين والكتب في الـ ComboBoxes
        loadComboBoxes(userCombo, bookCombo);

        return panel;
    }

    private void loadComboBoxes(JComboBox<Users> userCombo, JComboBox<Book> bookCombo) {
        userCombo.removeAllItems();
        bookCombo.removeAllItems();

        List<Users> users = em.createQuery("SELECT u FROM Users u", Users.class).getResultList();
        List<Book> books = em.createQuery("SELECT b FROM Book b WHERE b.available = true", Book.class).getResultList();

        for (Users u : users) userCombo.addItem(u);
        for (Book b : books) bookCombo.addItem(b);
    }

    // تحميل البيانات في الجداول
    private void loadData() {
        userModel.setRowCount(0);
        bookModel.setRowCount(0);
        loanModel.setRowCount(0);

        List<Users> users = em.createQuery("SELECT u FROM Users u", Users.class).getResultList();
        for (Users u : users) userModel.addRow(new Object[]{u.getId(), u.getName(), u.getEmail()});

        List<Book> books = em.createQuery("SELECT b FROM Book b", Book.class).getResultList();
        for (Book b : books) bookModel.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.isAvailable()});

        List<Loan> loans = em.createQuery("SELECT l FROM Loan l", Loan.class).getResultList();
        for (Loan l : loans) loanModel.addRow(new Object[]{
                l.getId(), l.getUser().getName(), l.getBook().getTitle(),
                l.getLoanDate(), l.getDueDate(), l.isReturned()
        });
    }
}
