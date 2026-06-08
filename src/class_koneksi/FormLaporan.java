/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package class_koneksi;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;

/**
 *
 * @author User
 */
public class FormLaporan extends javax.swing.JDialog {
     private PreparedStatement ps;
    private ResultSet rs;
    private final Connection konDB;
    DefaultTableModel tabelModel;
    JasperDesign jasDes;
    JasperReport jasrep;
    JasperPrint jasp;
    JasperViewer jasv;
    private String idTransaksiTerpilih = "";
    

    
    public FormLaporan() {
       
        initComponents();
         konDB = kelaskoneksi.koneksiDB();
           tableTransaksi.setModel(getModelTransaksi());
    }

 public DefaultTableModel getModelTransaksi(){
        
    Object data [][] = null;

    try{
      String query = "SELECT t.id, u.nama, t.total_harga, "
              + "t.jumlah_item, t.tanggal_transaksi "
              + "FROM transaksi t INNER JOIN user u "
              + "ON u.id = t.user_id";

      ps = konDB.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
      rs = ps.executeQuery();

      rs.last();
      int i = rs.getRow();
      rs.beforeFirst();
      data = new Object[i][5];
      i = 0;

      while(rs.next()){
        data[i][0] = rs.getString("id");
        data[i][1] = rs.getString("nama");
        data[i][2] = rs.getString("total_harga");
        data[i][3] = rs.getString("jumlah_item");
        data[i][4] = rs.getString("tanggal_transaksi");
        i++;
      }
    }catch(SQLException e){
      System.out.println("model transaksi error, " +e.getMessage());
    }

    String[] judulTabel = {"ID", "NAMA KASIR", "TOTAL HARGA", "JML ITEM", "TANGGAL TRANSAKSI"};
        DefaultTableModel tabelModel = new DefaultTableModel(data, judulTabel);
    return tabelModel;
  }
 
 public DefaultTableModel getModelIDTransaksi(String IDTransaksi){
 Object data [][] = null;
 
 try{
//  String sql = "SELECT i.nama, dt.quantity, dt.subtotal_harga"
//               +"FROM detail_transaksi dt INNER JOIN item i"
//               +"ON dt.item_id = i.id"
//               +"WHERE dt.transaksi_id = "+IDTransaksi;

String sql =
"SELECT i.nama, dt.quantity, dt.subtotal_harga " +
"FROM detail_transaksi dt " +
"INNER JOIN item i ON dt.item_id = i.id " +
"WHERE dt.transaksi_id = ?";
  
  ps = konDB.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
  ps.setString(1, IDTransaksi);

  rs = ps.executeQuery();
  
  rs.last();
  int i = rs.getRow();
  rs.beforeFirst();
  data = new Object[i][3];
  i = 0;
  
  while(rs.next()){
  data [i][0] = rs.getString("nama");
  data [i][1] = rs.getString("quantity");
  data [i][2] = rs.getString("subtotal_harga");
  i++;
  }
  
 }catch(SQLException e){
     System.out.println("GET MODEL TTRANSAKSI ERROR"+e.getMessage());
 }
 String [] judultable = {"NAMA ITEM","QUANTITY", "SUBTOTAL"};
 tabelModel = new DefaultTableModel(data,judultable);
 return tabelModel;
 
 }
 
 
 public DefaultTableModel getModelSearch(String pencarian){
 Object data [][] = null;
 
 try{
 String sql =
"SELECT t.id, u.nama, t.total_harga, " +
"t.jumlah_item, t.tanggal_transaksi " +
"FROM transaksi t " +
"INNER JOIN user u ON u.id = t.user_id " +
"WHERE u.nama LIKE ?";
    ps = konDB.prepareStatement(sql,ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
    ps.setString(1, pencarian + "%");
    rs = ps.executeQuery();
    
    rs.last();
    int i = rs.getRow();
    rs.beforeFirst();
    data = new Object [i][5];
    i = 0;
    
    while(rs.next()){
    data [i][0] = rs.getString("id");
    data [i][1] = rs.getString("nama");
    data [i][2] = rs.getString("total_harga");
    data [i][3] = rs.getString("jumlah_item");
    data [i][4] = rs.getString("tanggal_transaksi");
     i++;
    }
    
 }catch(SQLException e){
     System.out.println("GET MODEL SEARCH ERROR GES"+e.getMessage());
 }
 String [] jdlTbale = {"ID","NAMA KASIR", "TOTAL HARGA","JML ITEM","TGL TRANSAKSI"};
 tabelModel = new DefaultTableModel (data,jdlTbale);
 return tabelModel;
 } 
 

    
 
 
 
 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel3 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtsearch = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tableTransaksi = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        dt_transaksi = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        btncetak = new javax.swing.JButton();

        jLabel3.setFont(new java.awt.Font("MS Reference Sans Serif", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 204, 51));
        jLabel3.setText("id item");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "NAMA KASIR", "TOTAL HARGA", "JML ITEM", "TGL TRANSAKSI"
            }
        ));
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(3).setHeaderValue("JML ITEM");
            jTable1.getColumnModel().getColumn(4).setHeaderValue("TGL TRANSAKSI");
        }

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(51, 51, 255));

        jLabel1.setFont(new java.awt.Font("Palatino Linotype", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(153, 153, 153));
        jLabel1.setText("FORM DETAIL TRANSAKSI");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(392, 392, 392)
                .addComponent(jLabel1)
                .addContainerGap(475, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(jLabel1)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        jLabel2.setFont(new java.awt.Font("Palatino Linotype", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(153, 153, 153));
        jLabel2.setText("Search");

        jLabel4.setFont(new java.awt.Font("Palatino Linotype", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(153, 153, 153));
        jLabel4.setText("TRANSAKSI");

        txtsearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtsearchKeyReleased(evt);
            }
        });

        tableTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "NAMA KASIR", "TOTAL HARGA", "JML ITEM", "TGL TRANSAKSI"
            }
        ));
        tableTransaksi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableTransaksiMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tableTransaksi);
        if (tableTransaksi.getColumnModel().getColumnCount() > 0) {
            tableTransaksi.getColumnModel().getColumn(3).setHeaderValue("JML ITEM");
            tableTransaksi.getColumnModel().getColumn(4).setHeaderValue("TGL TRANSAKSI");
        }

        dt_transaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "NAMA ITEM", "QUANTITY", "SUB TOTAL"
            }
        ));
        jScrollPane3.setViewportView(dt_transaksi);

        jLabel5.setFont(new java.awt.Font("Palatino Linotype", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(153, 153, 153));
        jLabel5.setText("DETAIL TRANSAKSI");

        btncetak.setText("Cetak ");
        btncetak.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btncetakActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2)
                        .addGap(28, 28, 28))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(118, 118, 118)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 596, Short.MAX_VALUE)))
                .addComponent(txtsearch, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(113, 113, 113))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(107, 107, 107)
                                .addComponent(jLabel5))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(75, 75, 75)
                                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 869, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btncetak, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(79, 79, 79)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 869, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(204, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 81, Short.MAX_VALUE)
                        .addComponent(jLabel4)
                        .addGap(201, 201, 201)
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(72, 72, 72))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(46, 46, 46)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(txtsearch, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(169, 169, 169)
                        .addComponent(btncetak, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                    .addContainerGap(245, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(281, 281, 281)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tableTransaksiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableTransaksiMouseClicked
 int row = tableTransaksi.getSelectedRow();

if(row == -1){
    return;
}

Object value = tableTransaksi.getValueAt(row,0);

if(value == null){
    return;
}

idTransaksiTerpilih = value.toString();

dt_transaksi.setModel(
    getModelIDTransaksi(idTransaksiTerpilih)
);
//     String idTransaksi = tabelModel.getValueAt(tableTransaksi.getSelectedRow(),0).toString();
//    dt_transaksi.setModel(getModelTransaksi());
//    
    }//GEN-LAST:event_tableTransaksiMouseClicked

    private void txtsearchKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtsearchKeyReleased
       if(txtsearch.getText().isEmpty()){
      tableTransaksi.setModel(getModelTransaksi());
    }else{
        tableTransaksi.setModel(getModelSearch(txtsearch.getText()));
    }
       
    }//GEN-LAST:event_txtsearchKeyReleased

    private void btncetakActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btncetakActionPerformed
         String id = JOptionPane.showInputDialog("MASUKAN ID PEMBELIAN");
        try {
     
            
//        if(idTransaksiTerpilih.isEmpty()){
//    JOptionPane.showMessageDialog(
//        null,
//        "Pilih transaksi terlebih dahulu"
//    );
//    return;
//}


     InputStream report =
getClass().getResourceAsStream(
"/class_koneksi/Struk.jasper");

HashMap param = new HashMap();
param.put(
    "p_id_transaksi",
    Integer.parseInt(id)
);

jasp =
JasperFillManager.fillReport(
report,
param,
konDB);

JasperViewer.viewReport(jasp, false);


    } catch (Exception e) {
  
         e.printStackTrace();
     
        JOptionPane.showMessageDialog(
                null,
              
                "Gagal membuka laporan\n" + e.getMessage(),
                "CETAK LAPORAN",
                JOptionPane.ERROR_MESSAGE
        );
    }

    }//GEN-LAST:event_btncetakActionPerformed
//    catch(SQLException e){
//        JOptionPane.showMessageDialog(null, "Gagal Membuka struk laporan" +e,"CETAK LAPORAN",JOptionPane.ERROR_MESSAGE);
//    };
    
    
     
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
            java.util.logging.Logger.getLogger(FormLaporan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FormLaporan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FormLaporan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FormLaporan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                FormLaporan dialog = new FormLaporan();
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
    private javax.swing.JButton btncetak;
    private javax.swing.JTable dt_transaksi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable tableTransaksi;
    private javax.swing.JTextField txtsearch;
    // End of variables declaration//GEN-END:variables
}
