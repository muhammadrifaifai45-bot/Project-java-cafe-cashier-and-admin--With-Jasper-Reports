package class_koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author User
 */
public class formitem extends javax.swing.JDialog {

    private PreparedStatement ps;
    private ResultSet rs;
    private final Connection konDB;
    DefaultTableModel tabelModel;

    public formitem() {
        initComponents();
        konDB = kelaskoneksi.koneksiDB();
    }

    //1
    public DefaultTableModel getModelitem() {

        Object[][] data = null;

        try {
            String query = "SELECT kategori.nama AS nama_kategori, item.id, item.nama, item.harga "
                    + "FROM kategori INNER JOIN Item "
                    + "ON kategori.id = item.kategori_id "
                    + "ORDER BY item.id";

            ps = konDB.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            rs = ps.executeQuery();
            rs.last();
            int i = rs.getRow();
            rs.beforeFirst();

            data = new Object[i][4]; //jumlah kolom

            i = 0;

            while (rs.next()) {
                data[i][0] = rs.getString("id");
                data[i][1] = rs.getString("nama_kategori");
                data[i][2] = rs.getString("nama");
                data[i][3] = rs.getString("harga");
                i++;
            }

        } catch (SQLException e) {
            System.out.println("model item error" + e.getMessage());
        }

        String[] judulTabel = {"id item ", "nama_kategori", "nama item", "harga"};
        tabelModel = new DefaultTableModel(data, judulTabel);
        return tabelModel;

    }

    public void comkat() {
        try {
            String query = "SELECT id, nama FROM kategori";
            ps = konDB.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            rs = ps.executeQuery();

            comkat.removeAllItems();
            comkat.addItem("Pilih:");

            while (rs.next()) {
                comkat.addItem(rs.getString("id") + "-" + rs.getString("nama"));
            }

        } catch (SQLException e) {
            System.out.println("combo error" + e.getMessage());
        }
    }

    public void clearData() {
        comkat.setSelectedIndex(0);
        txt_id.setText("");
        txt_nm.setText("");
        txt_cari.setText("");
        txt_hg.setText("");

    }

    //tampil data 
    public void tampilData() {
        try {
            String query = "SELECT kategori.nama AS nama_kategori, item.kategori_id, item.nama, item.harga "
                    + "FROM kategori INNER JOIN Item "
                    + "ON kategori.id = item.kategori_id "
                    + "WHERE item.id=?";
            ps = konDB.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ps.setString(1, txt_id.getText());
            rs = ps.executeQuery();

            if (rs.next()) {
                comkat.setSelectedItem(rs.getString("kategori_id") + "-" + rs.getString("nama_kategori"));
                txt_nm.setText(rs.getString("nama"));
                txt_hg.setText(rs.getString("harga"));

            } else {
                clearData();
            }

        } catch (SQLException e) {
            System.out.println("tampil data error " + e.getMessage());
        }
    }
    
    //add item
    public void addData(){
        try{
            String addItem = "INSERT INTO item VALUES(?,?,?,?)";
            ps = konDB.prepareStatement(addItem, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ps.setString(1, null);
            ps.setString(2, comkat.getSelectedItem().toString().substring(0,1));
            ps.setString(3, txt_nm.getText());
            ps.setString(4, txt_hg.getText());
            ps.executeUpdate();
            
            //ambil id terakhir 
            String lastId = "SELECT id FROM item ORDER BY id DESC LIMIT 1";
            ps = konDB.prepareStatement(lastId, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            rs = ps.executeQuery();
            rs.first();
            String ambilId = rs.getString("id");
            //select pakai executeQuery karena untuk menampilkan data
            //kalau insert pakai executeUpdate
            
            
            //add stok
            String addStok = "INSERT INTO stok VALUES(?,?,?,now())";
            ps = konDB.prepareStatement(addStok, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ps.setString(1, null);
            ps.setString(2, ambilId);
            ps.setString(3, "0");
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "add data SUKSES");
        } catch(SQLException e){
            System.out.println("add error " +e.getMessage());
            JOptionPane.showMessageDialog(null, "add data gagal");
        }
    }
    
    //update
    public void update(){
        try{
            String query = "UPDATE item SET kategori_id=?, nama=?, harga=? WHERE id=?";
            ps = konDB.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ps.setString(1, comkat.getSelectedItem().toString().split("-")[0]);
            ps.setString(2, txt_nm.getText());
            ps.setString(3, txt_hg.getText());
            ps.setString(4, txt_id.getText());
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "update data sukses");
        } catch(SQLException e){
            System.out.println("update error " +e.getMessage());
            JOptionPane.showMessageDialog(null, "update data gagal");
        }
    }
    
    //delete
    public void deleteData(){
       try{
           //hps stok
            String delstok = "DELETE FROM stok WHERE item_id=?";
            ps = konDB.prepareStatement(delstok, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            
            ps.setString(1, txt_id.getText());
            ps.executeUpdate();
            
            //hps item
            String deltem = "DELETE FROM item WHERE id=?";
            ps = konDB.prepareStatement(deltem, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            
            ps.setString(1, txt_id.getText());
            ps.executeUpdate();
            
            JOptionPane.showMessageDialog(null, "berhasil hapus");
        } catch(SQLException e){
            JOptionPane.showMessageDialog(null, "gagal hapus"+ e.getMessage());
        } 
    }
    
public DefaultTableModel getModelSearch(String cari) {

    Object[][] data = null;
    boolean isNumber = cari.matches("\\d+"); // cek input angka

    try {
        String query;

        if (isNumber) {
            // 🔢 INPUT ANGKA → CARI ID SAJA
            query = "SELECT item.id, kategori.nama AS nama_kategori, item.nama, item.harga "
                  + "FROM item "
                  + "JOIN kategori ON kategori.id = item.kategori_id "
                  + "WHERE item.id LIKE ?";

            ps = konDB.prepareStatement(query,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_READ_ONLY);
            ps.setString(1, "%" + cari + "%");

        } else {
            // 🔤 INPUT HURUF → CARI NAMA & KATEGORI
            query = "SELECT item.id, kategori.nama AS nama_kategori, item.nama, item.harga "
                  + "FROM item "
                  + "JOIN kategori ON kategori.id = item.kategori_id "
                  + "WHERE item.nama LIKE ? "
                  + "OR kategori.nama LIKE ?";

            ps = konDB.prepareStatement(query,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_READ_ONLY);
            ps.setString(1, "%" + cari + "%");
            ps.setString(2, "%" + cari + "%");
        }

        rs = ps.executeQuery();

        rs.last();
        int row = rs.getRow();
        rs.beforeFirst();

        data = new Object[row][4];
        int i = 0;

        while (rs.next()) {
            data[i][0] = rs.getString("id");
            data[i][1] = rs.getString("nama_kategori");
            data[i][2] = rs.getString("nama");
            data[i][3] = rs.getString("harga");
            i++;
        }

    } catch (SQLException e) {
        System.out.println("model search error: " + e.getMessage());
    }

    String[] judul = {"ID", "KATEGORI", "NAMA", "HARGA"};
    return new DefaultTableModel(data, judul);
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txt_id = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txt_nm = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txt_hg = new javax.swing.JTextField();
        comkat = new javax.swing.JComboBox();
        jLabel6 = new javax.swing.JLabel();
        txt_cari = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tb = new javax.swing.JTable();
        btn_add = new javax.swing.JButton();
        btn_btl = new javax.swing.JButton();
        btn_up = new javax.swing.JButton();
        btn_hps = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        jPanel1.setBackground(new java.awt.Color(255, 204, 255));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel1.setText("FORM ITEM");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(292, 292, 292)
                .addComponent(jLabel1)
                .addContainerGap(445, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(28, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(22, 22, 22))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel2.setText("ID ITEM");

        txt_id.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel3.setText("KATEGORI");

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel4.setText("NAMA ITEM");

        txt_nm.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txt_nm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_nmActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel5.setText("HARGA");

        txt_hg.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N

        comkat.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        comkat.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        comkat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comkatActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(204, 0, 0));
        jLabel6.setText("Search by Item");

        txt_cari.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        txt_cari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txt_cariKeyReleased(evt);
            }
        });

        tb.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "KATEGORI", "NAMA", "HARGA"
            }
        ));
        tb.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tb);

        btn_add.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btn_add.setText("ADD");
        btn_add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_addActionPerformed(evt);
            }
        });

        btn_btl.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btn_btl.setForeground(new java.awt.Color(255, 0, 0));
        btn_btl.setText("CANCEL");
        btn_btl.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_btlActionPerformed(evt);
            }
        });

        btn_up.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btn_up.setText("UPDATE");
        btn_up.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_upActionPerformed(evt);
            }
        });

        btn_hps.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btn_hps.setForeground(new java.awt.Color(255, 0, 0));
        btn_hps.setText("DELETE");
        btn_hps.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_hpsActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(comkat, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txt_id, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txt_hg, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addGap(18, 18, 18)
                                .addComponent(txt_nm, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(95, 95, 95)
                        .addComponent(jLabel6)
                        .addGap(31, 31, 31)
                        .addComponent(txt_cari, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1))
                .addGap(26, 26, 26)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_add, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_up, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_hps, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_btl, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2)
                    .addComponent(txt_id, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(comkat, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_nm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txt_hg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(txt_cari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btn_add)
                        .addGap(7, 7, 7)
                        .addComponent(btn_up)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_btl)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_hps))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(72, 72, 72))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txt_nmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_nmActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txt_nmActionPerformed

    private void btn_hpsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_hpsActionPerformed
        int jawab = JOptionPane.showConfirmDialog(null, "yakin delete?", "confrim", JOptionPane.YES_NO_CANCEL_OPTION);
        if (jawab == JOptionPane.YES_OPTION){
            deleteData();
            tb.setModel(getModelitem());
        }
    }//GEN-LAST:event_btn_hpsActionPerformed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        tb.setModel(getModelitem());
        comkat();
    }//GEN-LAST:event_formWindowOpened

    private void tbMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbMouseClicked
        txt_id.setText(tabelModel.getValueAt(tb.getSelectedRow(), 0).toString());
        tampilData();
    }//GEN-LAST:event_tbMouseClicked

    private void btn_btlActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_btlActionPerformed
        clearData();
        tb.setModel(getModelitem());
    }//GEN-LAST:event_btn_btlActionPerformed

    private void btn_addActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_addActionPerformed
        if(comkat.getSelectedItem().equals("")){
            JOptionPane.showMessageDialog(null, "kategori wajib dipilih");            
        }else{
            addData();
        }
        clearData();
        tb.setModel(getModelitem());
    }//GEN-LAST:event_btn_addActionPerformed

    private void btn_upActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_upActionPerformed
        update();
        tb.setModel(getModelitem());
    }//GEN-LAST:event_btn_upActionPerformed

    private void txt_cariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txt_cariKeyReleased
   if (txt_cari.getText().trim().equals("")) {
        tb.setModel(getModelitem());
    } else {
        tb.setModel(getModelSearch(txt_cari.getText()));
    }
    }//GEN-LAST:event_txt_cariKeyReleased

    private void comkatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comkatActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comkatActionPerformed

   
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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(formitem.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(formitem.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(formitem.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(formitem.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                formitem dialog = new formitem();
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    
   
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_add;
    private javax.swing.JButton btn_btl;
    private javax.swing.JButton btn_hps;
    private javax.swing.JButton btn_up;
    private javax.swing.JComboBox comkat;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tb;
    private javax.swing.JTextField txt_cari;
    private javax.swing.JTextField txt_hg;
    private javax.swing.JTextField txt_id;
    private javax.swing.JTextField txt_nm;
    // End of variables declaration//GEN-END:variables
}
