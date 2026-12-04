package project;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import project.swing.PanelBank;
import project.swing.PanelCard;

public class receiptdeli extends JFrame {

    private static final java.util.logging.Logger logger= java.util.logging.Logger.getLogger(recieptt.class.getName());

    private member memberPage;
    private shop inputShop;
    private double total;
    private double point;

    private JTextArea txtProductList;
    private JLabel lblDate, lblTime, lblLogo;
    private PanelBank panelBank;
    private PanelCard panelCard;
    private JPanel panelCardAndBank;
    private JComboBox<String> cmbPayment;

    // Address
    private JPanel panelAddress;
    private JTextField txtName, txtAddress, txtVillage, txtSubdistrict;
    private JButton btnPayOrAddress;
    private boolean addressMode = false;
    
    public receiptdeli(member m, double total, double point, shop s) {
        this.memberPage = m;
        this.total = total;
        this.point = point;
        this.inputShop = s;

        setUndecorated(true);
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        initUI();

        if (inputShop != null) {
            String productText = inputShop.setTextarea();
            setProductList(productText);
        }
    }

    private void initUI() {
        // ============= HEADER ====================
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        lblLogo = new JLabel("RECEIPT", JLabel.LEFT);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        header.add(lblLogo, BorderLayout.WEST);

        JPanel timePanel = new JPanel(new GridLayout(2, 1));
        timePanel.setOpaque(false);
        lblDate = new JLabel();
        lblTime = new JLabel();
        lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        timePanel.add(lblDate);
        timePanel.add(lblTime);
        header.add(timePanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        setTimeThread();

        // ============= LEFT (Product List) ====================
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(new Color(250, 250, 200));
        leftPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Purchased Items", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        leftPanel.add(lblTitle, BorderLayout.NORTH);

        txtProductList = new JTextArea();
        txtProductList.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtProductList.setEditable(false);
        txtProductList.setOpaque(false);
        JScrollPane scroll = new JScrollPane(txtProductList);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        leftPanel.add(scroll, BorderLayout.CENTER);

        JPanel bottomSummary = new JPanel(new GridLayout(2, 2, 10, 10));
        bottomSummary.setOpaque(false);
        bottomSummary.add(new JLabel("Total:"));
        bottomSummary.add(new JLabel(total + " baht"));
        bottomSummary.add(new JLabel("My Point:"));
        bottomSummary.add(new JLabel(point + " point"));
        leftPanel.add(bottomSummary, BorderLayout.SOUTH);

        // ============= RIGHT (Payment & Address) ====================
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(new Color(182, 243, 201));
        rightPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblPayment = new JLabel("Payment Method", JLabel.CENTER);
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 20));
        rightPanel.add(lblPayment, BorderLayout.NORTH);

        // Panel Card / Bank
        panelCardAndBank = new JPanel(new CardLayout());
        panelCard = new PanelCard();
        panelBank = new PanelBank();
        panelCardAndBank.add(panelCard, "CARD");
        panelCardAndBank.add(panelBank, "BANK");

        cmbPayment = new JComboBox<>(new String[]{"CARD", "BANK"});
        cmbPayment.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        cmbPayment.addActionListener(e -> {
            CardLayout cl = (CardLayout) panelCardAndBank.getLayout();
            cl.show(panelCardAndBank,
                    cmbPayment.getSelectedIndex() == 0 ? "CARD" : "BANK");
        });

        JPanel paySelect = new JPanel(new BorderLayout(10, 10));
        paySelect.setOpaque(false);
        paySelect.add(cmbPayment, BorderLayout.NORTH);
        paySelect.add(panelCardAndBank, BorderLayout.CENTER);
        rightPanel.add(paySelect, BorderLayout.CENTER);

        // panelAddress
        panelAddress = new JPanel(new GridLayout(7, 2, 10, 10));
        panelAddress.setOpaque(false);
        txtName = new JTextField();
        txtAddress = new JTextField();
        txtVillage = new JTextField();
        txtSubdistrict = new JTextField();

        JTextField txtDistrict = new JTextField("Sriracha"); // fixed
        txtDistrict.setEditable(false);
        JTextField txtProvince = new JTextField("Chonburi"); // fixed
        txtProvince.setEditable(false);
        JTextField txtPostal = new JTextField("20230"); // fixed
        txtPostal.setEditable(false);

        panelAddress.add(new JLabel("Name:"));
        panelAddress.add(txtName);
        panelAddress.add(new JLabel("Address:"));
        panelAddress.add(txtAddress);
        panelAddress.add(new JLabel("Village:"));
        panelAddress.add(txtVillage);
        panelAddress.add(new JLabel("Subdistrict:"));
        panelAddress.add(txtSubdistrict);
        panelAddress.add(new JLabel("District:"));
        panelAddress.add(txtDistrict);
        panelAddress.add(new JLabel("Province:"));
        panelAddress.add(txtProvince);
        panelAddress.add(new JLabel("Postal Code:"));
        panelAddress.add(txtPostal);

        //  Back / PayBill/Address
        JPanel btnPanel = new JPanel();
        btnPayOrAddress = new JButton("Address"); 
        JButton btnBack = new JButton("Back");
        btnPayOrAddress.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        btnPanel.add(btnBack);
        btnPanel.add(btnPayOrAddress);
        rightPanel.add(btnPanel, BorderLayout.SOUTH);

        btnPayOrAddress.addActionListener(e -> {
            if (!addressMode) {
                addressMode = true;
                rightPanel.remove(paySelect);
                rightPanel.add(panelAddress, BorderLayout.CENTER);
                btnPayOrAddress.setText("Pay Bill");
                rightPanel.revalidate();
                rightPanel.repaint();
            } else {
                handlePaymentWithAddress();
            }
        });

        btnBack.addActionListener(e -> {
            dispose();
            if (memberPage != null) memberPage.setVisible(true);
        });

        // ============= Split ====================
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setDividerLocation(450);
        split.setDividerSize(4);
        add(split, BorderLayout.CENTER);

        // shop textarae
        if (inputShop != null) {
            String productList = inputShop.setTextarea(); 
            setProductList(productList);
        }
    }

    private void setProductList(String listText) {
        txtProductList.setText(listText + "\n\nThank you for your purchase!");
    }

    private void handlePaymentWithAddress() {
        String card = panelCard.getInputValueC().trim();
        String bank = panelBank.getInputValueB().trim();

        if (!card.isEmpty()) {
            if (!card.matches("\\d{6}")) {
                JOptionPane.showMessageDialog(this, "Card must be 6 digits!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else if (!bank.isEmpty()) {
            if (!bank.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(this, "Bank must be 10 digits!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please fill in Card or Bank number!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (txtName.getText().isEmpty() || txtAddress.getText().isEmpty() || txtVillage.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all address fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Payment Successful!\n" +
                "Name: " + txtName.getText() +
                "\nAddress: " + txtAddress.getText() +
                "\nVillage: " + txtVillage.getText() +
                "\nSubdistrict: " + txtSubdistrict.getText() +
                "\nDistrict: Siracha" +
                "\nProvince: Chonburi" +
                "\nPostal: 20230\n+ " + point + " point");

        if (memberPage != null) {
            memberPage.setPoint(memberPage.getPoint() + point);
            memberPage.setVisible(true);
        }
        dispose();
    }

    private void setTimeThread() {
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    logger.log(java.util.logging.Level.SEVERE, null, e);
                }
                Date d = new Date();
                lblDate.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH).format(d));
                lblTime.setText(new SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).format(d));
            }
        }).start();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
    /* Set the Nimbus look and feel */
    //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
    /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
     */
    try {
        for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) {
                javax.swing.UIManager.setLookAndFeel(info.getClassName());
                break;
            }
        }
    } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
        logger.log(java.util.logging.Level.SEVERE, null, ex);
    }
    //</editor-fold>

    /* Create and display the form */
    SwingUtilities.invokeLater(() -> new receiptdeli(null, 85.0, 3.0, null).setVisible(true));
    }
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables

